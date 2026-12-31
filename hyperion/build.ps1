#requires -Version 7.0
param([string]$Instance=$env:HYPERION_INSTANCE,[string]$Jdk=$env:JAVA_HOME,[string]$Version)
$ErrorActionPreference='Stop'
if($Version -and $Version -notmatch '^[0-9A-Za-z][0-9A-Za-z.-]*$'){throw "Invalid version: $Version"}
. "$PSScriptRoot/environment.ps1"
$Instance=Resolve-HyperionInstance $Instance
$Jdk=Resolve-HyperionJdk $Jdk
$langRoot=Join-Path $PSScriptRoot 'src\main\resources\assets\hyperion\lang'
$expected=Get-Content -Raw -Encoding utf8 -LiteralPath "$langRoot/en_us.json" | ConvertFrom-Json -AsHashtable
foreach($code in 'zh_cn','en_us','en_gb','fr_fr','ru_ru'){
    $local=Get-Content -Raw -Encoding utf8 -LiteralPath "$langRoot/$code.json" | ConvertFrom-Json -AsHashtable
    $keys=@($local.Keys | Where-Object {$_ -match '^(hyperion\.|key\.hyperion\.)'})
    if(Compare-Object @($expected.Keys) $keys -CaseSensitive){throw "Unexpected translation keys in $code"}
    foreach($id in $expected.Keys){
        $v=$local[$id]
        if([string]::IsNullOrWhiteSpace($v) -or [regex]::Matches($v,'%s').Count -ne [regex]::Matches($expected[$id],'%s').Count){throw "Missing value or argument in $code $id"}
        if($code -ne 'zh_cn' -and $v -match '[\u3400-\u9fff]'){throw "Untranslated label in $code $id"}
    }
}
Write-Output "Validated $($expected.Count) translations per locale"
$game=Get-HyperionGame $Instance
$legacy=$game.Version.StartsWith('1.')
$javaRelease=if([version]$game.Version -lt [version]'1.20.5'){'17'}elseif($legacy){'21'}else{'25'}
$lib=Join-Path $game.Root 'libraries'
$loaderVersion=$game.LoaderVersion
Write-Output "Building for Minecraft $($game.Version), Fabric Loader $loaderVersion, $(Split-Path -Leaf $game.Api)"
$out=Join-Path $PSScriptRoot ('build\stage-'+[Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $out -Force | Out-Null
# A running client or a second build can hold a lock on a shared dependency JAR on Windows.
$deps=Join-Path "$out.src" 'dependencies'
$null=[IO.Directory]::CreateDirectory($deps)
$cp=@($game.Jar,"$lib\net\fabricmc\fabric-loader\$loaderVersion\fabric-loader-$loaderVersion.jar")
# Compile against MixinExtras supplied at runtime by Fabric Loader.
$loaderZip=[IO.Compression.ZipFile]::OpenRead($cp[1])
try{
    $extras=$loaderZip.Entries | Where-Object { $_.FullName -like 'META-INF/jars/mixinextras-fabric-*.jar' } | Select-Object -First 1
    if(!$extras){throw 'Fabric Loader is missing MixinExtras'}
    $extrasPath=Join-Path $deps $extras.Name
    [IO.Compression.ZipFileExtensions]::ExtractToFile($extras,$extrasPath,$true)
    $cp+=$extrasPath
}finally{$loaderZip.Dispose()}
foreach($entry in $game.Loader.libraries){
 if($entry.name -like 'org.ow2.asm:*'){
  $parts=$entry.name.Split(':')
  $cp+=Join-Path $lib ("org\ow2\asm\{0}\{1}\{0}-{1}.jar" -f $parts[1],$parts[2])
 }
 if($entry.name -like 'net.fabricmc:sponge-mixin:*'){
  $mixin=$entry.name.Split(':')[2]
  $cp+=Join-Path $lib "net\fabricmc\sponge-mixin\$mixin\sponge-mixin-$mixin.jar"
 }
}
foreach($l in $game.Meta.libraries){if($l.downloads.artifact.path){$file=Join-Path $lib $l.downloads.artifact.path;if(Test-Path $file){$cp+=$file}}}
if($legacy){
    . "$PSScriptRoot/legacy.ps1"
    $mapper=Initialize-HyperionMapper $game $Jdk
    $cp[0]=$mapper.Client
    $cp+=$mapper.Api
}else{
$zip=[IO.Compression.ZipFile]::OpenRead($game.Api)
try{foreach($e in $zip.Entries){
 if($e.Name -match '^fabric-(api-base|key-mapping-api-v1|lifecycle-events-v1|screen-api-v1|rendering-v1)-.*\.jar$'){
  $d=Join-Path $deps $e.Name
  [IO.Compression.ZipFileExtensions]::ExtractToFile($e,$d,$true)
  $cp+=$d
 }
}}finally{$zip.Dispose()}
}
$target=$game.Version -replace '^(26\.[14])\.\d+$','$1'
. "$PSScriptRoot/sources.ps1"
$src=@(Get-HyperionSources $target "$out.src")
# All paths on one command line would exceed the limit of Windows when the project is in a longer directory.
$arguments="$out.args"
@('-proc:none','-Xmaxerrs','1000','--release',$javaRelease,'-encoding','UTF-8','-cp',($cp -join ';'),'-d',$out)+$src |
    ForEach-Object {'"'+$_.Replace('\','/')+'"'} | Set-Content -Encoding utf8NoBOM -LiteralPath $arguments
& "$Jdk\bin\javac.exe" '-J-Duser.language=en' "@$arguments"
if($LASTEXITCODE){throw "Compile failed"}
Copy-Item "$PSScriptRoot\src\main\resources\*" -Destination $out -Recurse -Force
if([version]$target -lt [version]'1.21.2'){
    Copy-Item "$PSScriptRoot/src/softalpha/resources/*" -Destination $out -Recurse -Force
}
if([version]$target -lt [version]'1.20.5'){
    Copy-Item "$PSScriptRoot/src/java17/resources/*" -Destination $out -Recurse -Force
}
$mod=Get-Content -Raw -LiteralPath "$out/fabric.mod.json" | ConvertFrom-Json
if($target -match '^(26\.1(\.|$)|1\.)'){
    $mixins="$out/hyperion.client.mixins.json"
    $hooks=Get-Content -Raw -LiteralPath $mixins | ConvertFrom-Json
    $hooks.client=@($hooks.client | Where-Object {$_ -notin 'TitlePauseLimitMixin','ShotHudMixin'})
    if($legacy){
        $hooks.client+='OptionsParent'
        $hooks | Add-Member -NotePropertyName plugin -NotePropertyValue 'dev.hyperion.client.LegacyMixinPlugin'
    }
    if($legacy -and [version]$target -ge [version]'1.21.6'){$hooks.client+='GraphicsAccess'}
    if($legacy -and [version]$target -ge [version]'1.21.6' -and [version]$target -lt [version]'1.21.11'){
        $hooks.client+='SliderAccess'
        $hooks.client=@($hooks.client | Where-Object {$_ -ne 'GlyphFilterMixin'})
        if([version]$target -lt [version]'1.21.9'){
            $hooks.client=@($hooks.client | Where-Object {$_ -ne 'BuilderAccess'})
        }
    }
    if($legacy -and [version]$target -lt [version]'1.21.6'){
        $hooks.client+=@('PixelsAccess','SliderAccess','LegacyHudMixin','MusicDelayMixin')
        if([version]$target -ge [version]'1.21.2'){$hooks.client+='Buffers'}
        if([version]$target -lt [version]'1.20.3'){$hooks.client+='WidgetHeight'}
        if([version]$target -lt [version]'1.20.2'){
            $hooks.client=@($hooks.client | Where-Object {$_ -notin 'DebugOpenMixin','DebugListAccess'})
        }
        $hooks.client=@($hooks.client | Where-Object {$_ -notin 'GuiBoundsMixin','NowPlayingMixin','GlyphFilterMixin','BuilderAccess'})
        $mod.mixins=@($mod.mixins | Where-Object {$_ -ne 'hyperion.fabric.mixins.json'})
        Remove-Item -LiteralPath "$out/hyperion.fabric.mixins.json"
    }
    $hooks | ConvertTo-Json -Depth 10 | Set-Content -Encoding utf8NoBOM -LiteralPath $mixins
}
if($Version){$mod.version=$Version}
if($target -eq '26.1'){
    $mod.depends.minecraft=@('26.1','26.1.1','26.1.2')
}elseif($target -ne '26.4'){
    $mod.depends.minecraft=$target
}else{
    Copy-Item "$PSScriptRoot/src/mc$target/resources/*" -Destination $out -Recurse -Force
    $mod.mixins+='hyperion.voxlumen.mixins.json'
}
if($legacy){
    $mod.depends.java=">=$javaRelease"
    $mod.depends.fabricloader='>=0.19.3'
    $mod.depends.PSObject.Properties.Remove('fabric-key-mapping-api-v1')
    $mod.depends | Add-Member -NotePropertyName 'fabric-key-binding-api-v1' -NotePropertyValue '*'
    foreach($name in $mod.mixins){
        $config=Get-Content -Raw -LiteralPath "$out/$name" | ConvertFrom-Json
        $config.compatibilityLevel="JAVA_$javaRelease"
        $config | ConvertTo-Json -Depth 10 | Set-Content -Encoding utf8NoBOM -LiteralPath "$out/$name"
    }
}
$mod | ConvertTo-Json -Depth 10 | Set-Content -Encoding utf8NoBOM -LiteralPath "$out/fabric.mod.json"
$jarPath="$PSScriptRoot\build\hyperion-$($mod.version)+mc$target.jar"
if($legacy){
    Invoke-HyperionMapper $mapper @('mod',$mapper.Map,'named','intermediary',$out,"$out.jar",$mapper.Client,$mapper.Api)
    Move-Item -LiteralPath "$out.jar" -Destination $jarPath -Force
}else{
    & "$Jdk\bin\jar.exe" --create --file $jarPath -C $out .
    if($LASTEXITCODE){throw "Packaging failed"}
}
if(Test-Path -LiteralPath "$out.src"){Remove-Item -LiteralPath "$out.src" -Recurse -Force}
Remove-Item -LiteralPath $out,$arguments -Recurse -Force
Write-Output $jarPath
