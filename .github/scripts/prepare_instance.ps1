#requires -Version 7.0
<#
下载编译所需的文件，生成 hyperion/build.ps1 能识别的 Fabric 实例。
只用于编译，不含资源文件和原生库，不能启动游戏。
#>
param(
    [Parameter(Mandatory)][string]$Minecraft,
    [Parameter(Mandatory)][string]$Loader,
    [Parameter(Mandatory)][string]$FabricApi,
    [Parameter(Mandatory)][string]$Root
)
$ErrorActionPreference='Stop'
$ProgressPreference='SilentlyContinue'
$maven='https://maven.fabricmc.net/'

# 下载文件。提供 SHA-1 时进行校验。
function Save-File([string]$Url,[string]$Path,[string]$Sha1){
    New-Item -ItemType Directory -Path (Split-Path $Path) -Force | Out-Null
    Invoke-WebRequest -Uri $Url -OutFile $Path -MaximumRetryCount 4 -RetryIntervalSec 3
    if($Sha1 -and (Get-FileHash -LiteralPath $Path -Algorithm SHA1).Hash -ne $Sha1){throw "Checksum mismatch: $Url"}
}
# 把 Maven 坐标转换为仓库内的路径。
function Get-MavenPath([string]$Name){
    $group,$artifact,$version,$classifier=$Name.Split(':')
    $file=(@($artifact,$version)+@($classifier | Where-Object {$_})) -join '-'
    "$($group.Replace('.','/'))/$artifact/$version/$file.jar"
}
# 读取 Maven 仓库提供的 SHA-1。
function Get-MavenSha1([string]$Url){
    (Invoke-RestMethod "$Url.sha1" -MaximumRetryCount 4 -RetryIntervalSec 3).Trim()
}

New-Item -ItemType Directory -Path $Root -Force | Out-Null
$Root=(Get-Item -LiteralPath $Root).FullName

$manifest=Invoke-RestMethod 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json' -MaximumRetryCount 4 -RetryIntervalSec 3
$entry=$manifest.versions | Where-Object id -EQ $Minecraft
if(!$entry){throw "Unknown Minecraft version: $Minecraft"}
$vanilla="$Root/versions/$Minecraft/$Minecraft"
Save-File $entry.url "$vanilla.json" $entry.sha1
$meta=Get-Content -Raw -LiteralPath "$vanilla.json" | ConvertFrom-Json
Save-File $meta.downloads.client.url "$vanilla.jar" $meta.downloads.client.sha1

$name="$Minecraft-Fabric-$Loader"
$instance="$Root/versions/$name"
Save-File "https://meta.fabricmc.net/v2/versions/loader/$Minecraft/$Loader/profile/json" "$instance/$name.json"
$fabric=Get-Content -Raw -LiteralPath "$instance/$name.json" | ConvertFrom-Json

$files=@(
    foreach($l in $meta.libraries){
        $a=$l.downloads.artifact
        if($a.path -and $l.name -notmatch ':natives-'){[pscustomobject]@{Url=$a.url;Path=$a.path;Sha1=$a.sha1}}
    }
    foreach($l in $fabric.libraries){
        $path=Get-MavenPath $l.name
        $url="$($l.url ?? $maven)$path"
        # Fabric 的清单没有提供 Fabric Loader 的 SHA-1。
        [pscustomobject]@{Url=$url;Path=$path;Sha1=$l.sha1 ?? (Get-MavenSha1 $url)}
    }
)
$missing=@($files | Where-Object {!$_.Sha1})
if($missing){throw "Missing checksum: $($missing.Path -join ', ')"}
foreach($f in $files){Save-File $f.Url "$Root/libraries/$($f.Path)" $f.Sha1}

$api=Get-MavenPath "net.fabricmc.fabric-api:fabric-api:$FabricApi"
Save-File "$maven$api" "$instance/mods/fabric-api-$FabricApi.jar" (Get-MavenSha1 "$maven$api")

Write-Output "Prepared $instance with $($files.Count) libraries"
