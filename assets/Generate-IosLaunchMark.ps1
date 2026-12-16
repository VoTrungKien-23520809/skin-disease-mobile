param()

# A static, asset-catalog image is required for the native iOS launch screen.
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$source = Join-Path $projectRoot 'androidApp\src\main\res\mipmap-xxxhdpi\ic_launcher.png'
$target = Join-Path $projectRoot 'iosApp\iosApp\Assets.xcassets\LaunchMark.imageset\launch-mark.png'
Copy-Item -LiteralPath $source -Destination $target -Force
