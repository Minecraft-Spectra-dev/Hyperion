# Shared only by the build and isolated client checks. No machine paths are stored in Git.
function Resolve-HyperionJdk {
    param([string]$Jdk = $env:JAVA_HOME)
    if (-not $Jdk) {
        $compiler = Get-Command javac.exe -ErrorAction SilentlyContinue
        if ($compiler) { $Jdk = Split-Path (Split-Path $compiler.Source) }
    }
    if (-not $Jdk) { throw 'Set JAVA_HOME to the JDK 25 installation or use -Jdk.' }
    foreach ($tool in 'java', 'javac', 'jar') {
        if (-not (Test-Path -LiteralPath "$Jdk/bin/$tool.exe" -PathType Leaf)) {
            throw "JDK tool missing: $Jdk/bin/$tool.exe. Set JAVA_HOME to JDK 25."
        }
    }
    return (Get-Item -LiteralPath $Jdk).FullName
}

function Resolve-HyperionInstance {
    param([string]$Instance = $env:HYPERION_INSTANCE)
    if (-not $Instance) { throw 'Set HYPERION_INSTANCE to a Fabric instance directory or use -Instance.' }
    $folder = Get-Item -LiteralPath $Instance
    $file=Join-Path $folder.FullName "$($folder.Name).json"
    if (-not (Test-Path -LiteralPath $file -PathType Leaf)) { throw "Missing instance manifest: $file" }
    return $folder.FullName
}

function Get-HyperionGame {
    param([string]$Instance)
    $folder=Get-Item -LiteralPath (Resolve-HyperionInstance $Instance)
    $versions=$folder.Parent.FullName
    $loader=Get-Content -Raw -LiteralPath "$folder/$($folder.Name).json" | ConvertFrom-Json
    # PCL can either inherit a vanilla profile or merge it into the Fabric instance.
    $meta=$loader
    $supported='^(26\.(1(\.[12])?|2|3|4(\.\d+)?)|1\.(20(\.[1-6])?|21(\.([1-9]|1[01]))?))$'
    if ($loader.inheritsFrom) {
        $base=$loader.inheritsFrom
        if ($base -notmatch $supported) { throw "Unsupported parent version: $base" }
        $meta=Get-Content -Raw -LiteralPath "$versions/$base/$base.json" | ConvertFrom-Json
    }
    $version=$meta.clientVersion ?? $meta.id
    if ($version -notmatch $supported) { throw "Unsupported Minecraft version: $version" }
    $jarId=$loader.jar ?? $loader.inheritsFrom ?? $folder.Name
    if ($jarId -ne $folder.Name -and $jarId -ne $version) { throw "Unsupported client JAR: $jarId" }
    $jar=Join-Path $versions "$jarId/$jarId.jar"
    if (!(Test-Path -LiteralPath $jar -PathType Leaf)) { throw "Missing game file: $jar" }
    $loaderLib=@($loader.libraries.name | Where-Object { $_ -like 'net.fabricmc:fabric-loader:*' })
    if ($loaderLib.Count -ne 1) { throw 'Expected one Fabric Loader library in the instance manifest.' }
    $api=@(Get-ChildItem -LiteralPath "$folder/mods" -File -Filter 'fabric-api-*.jar' |
        Where-Object { $_.Name -match '^fabric-api-\d.*\+(26\.\d+(\.\d+)?|1\.2[01](\.\d+)?)\.jar$' })
    $apiMatchesGame = $false
    if ($api.Count -eq 1) {
        $apiMatchesGame = $api[0].Name.EndsWith("+$version.jar") -or
            ($version -eq '26.4' -and $api[0].Name -match '\+26\.4\.\d+\.jar$')
    }
    if ($api.Count -ne 1 -or !$apiMatchesGame) { throw "Expected one Fabric API jar compatible with Minecraft $version in the instance mods directory." }
    [pscustomobject]@{
        Version=$version; LoaderVersion=$loaderLib[0].Split(':')[2]; Jar=$jar
        Meta=$meta; Loader=$loader; Api=$api[0].FullName; Root=(Split-Path $versions)
    }
}
