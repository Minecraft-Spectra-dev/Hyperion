# Fabric through Minecraft 1.21.11 runs mods in the intermediary namespace.
function Get-HyperionMappingTool {
    param($Name,$Version,$Hash,$Cache,$Libraries)
    $file="$Name-$Version.jar"
    $asm=$Name.StartsWith('asm')
    $group=if($asm){'org.ow2.asm'}else{'net.fabricmc'}
    $repo=if($asm){'https://repo.maven.apache.org/maven2'}else{'https://maven.fabricmc.net'}
    $path=$group.Replace('.','/')+"/$Name/$Version/$file"
    $target=Join-Path $Cache $file
    $gradle=if($env:GRADLE_USER_HOME){$env:GRADLE_USER_HOME}else{"$HOME/.gradle"}
    $sources=@($target,"$Libraries/$path")
    $sources+=@(Get-ChildItem -Path "$gradle/caches/modules-2/files-2.1/$group/$Name/$Version/*/$file" -File -ErrorAction SilentlyContinue | ForEach-Object FullName)
    foreach($source in $sources){
        if((Test-Path -LiteralPath $source) -and (Get-FileHash -LiteralPath $source).Hash -eq $Hash){return $source}
    }
    Invoke-WebRequest -Uri "$repo/$path" -OutFile "$target.part" -MaximumRetryCount 2
    if((Get-FileHash -LiteralPath "$target.part").Hash -ne $Hash){throw "Invalid dependency: $file"}
    Move-Item -LiteralPath "$target.part" -Destination $target -Force
    return $target
}

function Invoke-HyperionMapper {
    param($Context,[string[]]$Arguments)
    & "$($Context.Jdk)/bin/java.exe" -Xmx1800M -XX:ActiveProcessorCount=6 -cp $Context.Tools LegacyMappings @Arguments
    if($LASTEXITCODE){throw "Mapping failed: $($Arguments[0])"}
}

function Initialize-HyperionMapper {
    param($Game,$Jdk)
    $lib="$($Game.Root)/libraries"
    $version=$Game.Version
    $cache="$PSScriptRoot/build/mappings"
    $dir="$cache/$version"
    $null=[IO.Directory]::CreateDirectory($dir)
    $tools=@(
        Get-HyperionMappingTool tiny-remapper 0.15.0 A70B6C0BF045286AB33855D2CA0C284877E09B2E6EB3655DB487ABAC73FAE6F6 $cache $lib
        Get-HyperionMappingTool mapping-io 0.8.0 CF137C7F9049A8D4C0ADA8E765180462BF1CDA42172300821229AC2D46B6548C $cache $lib
        Get-HyperionMappingTool asm 9.9.1 6F3828A215C920059A5EFA2FB55C233D6C54EC5CADCA99CE1B1BDD10077C7DDD $cache $lib
        Get-HyperionMappingTool asm-analysis 9.9.1 6260BFFC8EC008DD1B713702C7994E2C94D188A3DA5BEF9E87278A16DF6A7522 $cache $lib
        Get-HyperionMappingTool asm-commons 9.9.1 C2319E014CE7199F2B7F7D56D6BB991863168C3F4B6CD6C9F542A4937EF7EF88 $cache $lib
        Get-HyperionMappingTool asm-tree 9.9.1 0F3555096B720B820BBACAB0B515589BEE0200BEE099BDA14C561738AE837BA1 $cache $lib
        Get-HyperionMappingTool asm-util 9.9.1 C5EBBBEAF68126AF094B42FA4800F59BC4413ABD02D95B9AEFAD722CD257E207 $cache $lib
    )
    $context=[pscustomobject]@{Dir=$dir;Jdk=$Jdk;Tools=(($tools+@($dir)) -join ';');Map="$dir/client.tiny";Client="$dir/named.jar";Api="$dir/api-named.jar"}
    & "$Jdk/bin/javac.exe" -proc:none -encoding UTF-8 -cp $context.Tools -d $dir "$PSScriptRoot/tools/LegacyMappings.java"
    if($LASTEXITCODE){throw 'Cannot compile the mapping helper'}
    $intermediary="$lib/net/fabricmc/intermediary/$version/intermediary-$version.jar"
    $mojang="$dir/client.txt"
    $entry=$Game.Meta.downloads.client_mappings
    if(!$entry -or $entry.url -notmatch '^https://(piston-data|launcher)\.mojang\.com/'){throw "Missing Mojang mappings for $version"}
    if(!(Test-Path -LiteralPath $mojang) -or (Get-FileHash -LiteralPath $mojang -Algorithm SHA1).Hash -ne $entry.sha1){
        Invoke-WebRequest -Uri $entry.url -OutFile "$mojang.part" -MaximumRetryCount 2
        if((Get-FileHash -LiteralPath "$mojang.part" -Algorithm SHA1).Hash -ne $entry.sha1){throw "Unexpected client mappings for $version"}
        Move-Item -LiteralPath "$mojang.part" -Destination $mojang -Force
    }
    $key=@((Get-FileHash $game.Jar).Hash,(Get-FileHash $intermediary).Hash,(Get-FileHash $Game.Api).Hash,$entry.sha1,(Get-FileHash "$PSScriptRoot/tools/LegacyMappings.java").Hash) -join ':'
    $outputs=@($context.Map,$context.Client,$context.Api)
    $valid=(Test-Path -LiteralPath "$dir/cache.key") -and (Get-Content -LiteralPath "$dir/cache.key" -TotalCount 1) -eq $key
    if($valid){
        $hashes=@(Get-Content -LiteralPath "$dir/cache.key" | Select-Object -Skip 1)
        foreach($i in 0..2){
            $valid=$valid -and (Test-Path -LiteralPath $outputs[$i]) -and (Get-FileHash -LiteralPath $outputs[$i]).Hash -eq $hashes[$i]
        }
    }
    if(!$valid){
        Invoke-HyperionMapper $context @('join',$mojang,$intermediary,$context.Map)
        $apiZip=[IO.Compression.ZipFile]::OpenRead($Game.Api)
        # Only use classes from this exact Fabric API, even after a downgrade.
        $modules="$dir/modules-$([Guid]::NewGuid().ToString('N'))"
        $null=[IO.Directory]::CreateDirectory($modules)
        try{
            foreach($e in $apiZip.Entries){
                if($e.Name -notmatch '^fabric-(api-base|key-binding-api-v1|lifecycle-events-v1|screen-api-v1|rendering-v1)-.*\.jar$'){continue}
                $module=Join-Path $dir $e.Name
                [IO.Compression.ZipFileExtensions]::ExtractToFile($e,$module,$true)
                $inner=[IO.Compression.ZipFile]::OpenRead($module)
                try{foreach($item in $inner.Entries){
                    if($item.FullName -notmatch '^net/fabricmc/[A-Za-z0-9_$/]+\.class$'){continue}
                    $dest=Join-Path $modules $item.FullName
                    $null=[IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($dest))
                    [IO.Compression.ZipFileExtensions]::ExtractToFile($item,$dest,$true)
                }}finally{$inner.Dispose()}
            }
        }finally{$apiZip.Dispose()}
        foreach($f in $context.Client,$context.Api){if(Test-Path $f){Remove-Item -LiteralPath $f}}
        Invoke-HyperionMapper $context @('classes',$context.Map,'official','named',$game.Jar,$context.Client)
        Invoke-HyperionMapper $context @('classes',$context.Map,'intermediary','named',$modules,$context.Api)
        Remove-Item -LiteralPath $modules -Recurse -Force
        $hashes=@(foreach($file in $outputs){(Get-FileHash -LiteralPath $file).Hash})
        Set-Content -LiteralPath "$dir/cache.key" -Value (@($key)+$hashes)
    }
    return $context
}
