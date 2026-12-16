param()

# API 26+ uses the adaptive icons. These PNGs are fallbacks for older launchers.
Add-Type -AssemblyName System.Drawing

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$sourcePath = Join-Path $projectRoot 'iosApp\iosApp\Assets.xcassets\AppIcon.appiconset\app-icon-1024.png'
$resRoot = Join-Path $projectRoot 'androidApp\src\main\res'
$source = [System.Drawing.Image]::FromFile($sourcePath)
$sizes = [ordered]@{ mdpi = 48; hdpi = 72; xhdpi = 96; xxhdpi = 144; xxxhdpi = 192 }

try {
    foreach ($density in $sizes.Keys) {
        $side = [int]$sizes[$density]
        $largeSide = $side * 4
        foreach ($round in @($false, $true)) {
            $large = New-Object System.Drawing.Bitmap($largeSide, $largeSide, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
            $graphics = [System.Drawing.Graphics]::FromImage($large)
            $path = New-Object System.Drawing.Drawing2D.GraphicsPath
            try {
                $graphics.Clear([System.Drawing.Color]::Transparent)
                $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
                $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                $margin = [float]($largeSide * 0.04)
                $width = [float]($largeSide - 2 * $margin)
                if ($round) {
                    $path.AddEllipse($margin, $margin, $width, $width)
                } else {
                    $diameter = [float]($largeSide * 0.30)
                    $right = [float]($margin + $width - $diameter)
                    $bottom = $right
                    $path.AddArc($margin, $margin, $diameter, $diameter, 180, 90)
                    $path.AddArc($right, $margin, $diameter, $diameter, 270, 90)
                    $path.AddArc($right, $bottom, $diameter, $diameter, 0, 90)
                    $path.AddArc($margin, $bottom, $diameter, $diameter, 90, 90)
                    $path.CloseFigure()
                }
                $graphics.SetClip($path)
                $graphics.DrawImage($source, 0, 0, $largeSide, $largeSide)
                $graphics.ResetClip()

                $small = New-Object System.Drawing.Bitmap($side, $side, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
                $smallGraphics = [System.Drawing.Graphics]::FromImage($small)
                try {
                    $smallGraphics.Clear([System.Drawing.Color]::Transparent)
                    $smallGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                    $smallGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
                    $smallGraphics.DrawImage($large, 0, 0, $side, $side)
                    $name = if ($round) { 'ic_launcher_round.png' } else { 'ic_launcher.png' }
                    $output = Join-Path (Join-Path $resRoot "mipmap-$density") $name
                    $small.Save($output, [System.Drawing.Imaging.ImageFormat]::Png)
                } finally {
                    $smallGraphics.Dispose()
                    $small.Dispose()
                }
            } finally {
                $path.Dispose()
                $graphics.Dispose()
                $large.Dispose()
            }
        }
    }
} finally {
    $source.Dispose()
}
