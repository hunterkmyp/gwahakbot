param([string]$sheet,[int]$cols,[int]$rows,[string]$names,[string]$outdir,[int]$size=720,[int]$trim=14)
Add-Type -AssemblyName System.Drawing
$s=[System.Drawing.Bitmap]::FromFile($sheet); $n=$names.Split(','); $cw=[int]($s.Width/$cols); $ch=[int]($s.Height/$rows)
$enc=[System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders()|?{$_.MimeType -eq 'image/jpeg'}
$p=New-Object System.Drawing.Imaging.EncoderParameters 1; $p.Param[0]=New-Object System.Drawing.Imaging.EncoderParameter ([System.Drawing.Imaging.Encoder]::Quality,[long]86)
$i=0
for($r=0;$r -lt $rows;$r++){ for($c=0;$c -lt $cols;$c++){ if($i -ge $n.Count){break}
  $src=New-Object System.Drawing.Rectangle ($c*$cw+$trim),($r*$ch+$trim),($cw-2*$trim),($ch-2*$trim)
  $h=[int]($size*$src.Height/$src.Width); $b=New-Object System.Drawing.Bitmap $size,$h; $g=[System.Drawing.Graphics]::FromImage($b); $g.InterpolationMode='HighQualityBicubic'
  $g.DrawImage($s,(New-Object System.Drawing.Rectangle 0,0,$size,$h),$src,[System.Drawing.GraphicsUnit]::Pixel)
  $b.Save((Join-Path $outdir ($n[$i]+'.jpg')),$enc,$p); $g.Dispose(); $b.Dispose(); $i++ } }
"sheet $($s.Width)x$($s.Height) cell ${cw}x${ch}"; $s.Dispose()
