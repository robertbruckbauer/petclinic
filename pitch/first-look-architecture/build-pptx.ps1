#Requires -Version 5.1
$ErrorActionPreference = 'Stop'

$TemplatePath = Join-Path (Split-Path $PSScriptRoot -Parent) 'slide-master.potx'
$OutputPath   = Join-Path $PSScriptRoot 'first-look-architecture.pptx'
$ImagesRoot   = Join-Path (Split-Path $PSScriptRoot -Parent) 'images'

if (-not (Test-Path -LiteralPath $TemplatePath)) {
    throw "Local slide master not found: $TemplatePath"
}

# Colors (RGB)
$Dark   = 0x3B3F41
$Yellow = 0xFFD631
$Mid    = 0x71787D
$Light  = 0xF5F5F5
$PaleY  = 0xFFF3C4
$White  = 0xFFFFFF

# Font sizes per element kind (identical in all pitch decks)
$SizeTitle       = 28
$SizeColumnTitle = 16
$SizeColumnBody  = 13
$SizeSmallCard   = 12
$SizeCode        = 14
$SizeQuote       = 18

# PowerPoint constants
$msoShapeRectangle = 1
$msoShapeRoundedRectangle = 5
$msoShapeOval = 9
$msoShapeHomePlate = 15
$msoShapeChevron = 52
$msoShapeCan = 13
$msoShapeDownArrow = 66
$msoShapeLeftArrow = 33
$msoShapeRightArrow = 34
$msoTrue = -1
$msoFalse = 0
$msoAnimEffectAppear = 10
$msoAnimTriggerOnPageClick = 1
$msoAnimTriggerWithPrevious = 2
$msoAnchorMiddle = 3
$msoAnchorTop = 1
$ppSaveAsOpenXMLPresentation = 24
$ppAlignLeft = 1
$ppAlignCenter = 2

function RGB([int]$hex) {
    $r = ($hex -shr 16) -band 0xFF
    $g = ($hex -shr 8) -band 0xFF
    $b = $hex -band 0xFF
    return ($r + ($g * 256) + ($b * 65536))
}

function In([double]$inches) { return ($inches * 72.0) }

function Get-PictureAspect([string]$path) {
    $ext = [IO.Path]::GetExtension($path).ToLowerInvariant()
    if ($ext -eq '.svg') {
        $raw = Get-Content -LiteralPath $path -Raw -Encoding UTF8
        if ($raw -match 'viewBox\s*=\s*[''"]?\s*([0-9.]+)\s+([0-9.]+)\s+([0-9.]+)\s+([0-9.]+)') {
            return [double]$Matches[3] / [double]$Matches[4]
        }
        $w = $null; $h = $null
        if ($raw -match '\bwidth\s*=\s*[''"]?([0-9.]+)') { $w = [double]$Matches[1] }
        if ($raw -match '\bheight\s*=\s*[''"]?([0-9.]+)') { $h = [double]$Matches[1] }
        if ($null -ne $w -and $null -ne $h -and $h -gt 0) { return $w / $h }
        throw "Could not read SVG aspect from $path"
    }
    Add-Type -AssemblyName System.Drawing
    $img = [System.Drawing.Image]::FromFile($path)
    $aspect = [double]$img.Width / [double]$img.Height
    $img.Dispose()
    return $aspect
}

function Add-CenteredPicture($slide, [string]$path, [double]$boxLeft, [double]$boxTop, [double]$boxWidth, [double]$boxHeight) {
    $aspect = Get-PictureAspect $path
    $w = $boxWidth
    $h = $w / $aspect
    if ($h -gt $boxHeight) {
        $h = $boxHeight
        $w = $h * $aspect
    }
    $left = $boxLeft + (($boxWidth - $w) / 2.0)
    $top = $boxTop + (($boxHeight - $h) / 2.0)
    return $slide.Shapes.AddPicture($path, $msoFalse, $msoTrue, (In $left), (In $top), (In $w), (In $h))
}

function Find-Layout($pres, [string]$name) {
    $want = $name.Trim()
    if ($want -eq 'Title only') { $want = 'Title Only' }
    $layouts = $pres.SlideMaster.CustomLayouts
    for ($i = 1; $i -le $layouts.Count; $i++) {
        if ($layouts.Item($i).Name.Trim() -eq $want) { return $layouts.Item($i) }
    }
    for ($i = 1; $i -le $layouts.Count; $i++) {
        if ($layouts.Item($i).Name.Trim() -like "*$want*") { return $layouts.Item($i) }
    }
    throw "Layout not found: $name"
}

function Remove-HeavyLayouts($pres) {
    $keep = @('Title Only', 'Title Slide', 'Section Header', 'Two Content', 'Comparison', 'Blank')
    $layouts = $pres.SlideMaster.CustomLayouts
    for ($i = $layouts.Count; $i -ge 1; $i--) {
        $n = $layouts.Item($i).Name.Trim()
        $match = $false
        foreach ($k in $keep) { if ($n -eq $k -or $n -like "$k*") { $match = $true; break } }
        if (-not $match) { $layouts.Item($i).Delete() }
    }
}

function Add-SlideFromLayout($pres, [string]$layoutName) {
    return $pres.Slides.AddSlide($pres.Slides.Count + 1, (Find-Layout $pres $layoutName))
}

function Set-TitleText($slide, [string]$text) {
    if ($null -ne $slide.Shapes.Title) {
        $slide.Shapes.Title.Left = (In 0.52)
        $slide.Shapes.Title.Top = (In 0.20)
        $slide.Shapes.Title.Width = (In 12.28)
        $slide.Shapes.Title.Height = (In 0.70)
        $slide.Shapes.Title.TextFrame2.AutoSize = 0
        $slide.Shapes.Title.TextFrame.VerticalAnchor = $msoAnchorMiddle
        $tr = $slide.Shapes.Title.TextFrame.TextRange
        $tr.Text = $text
        $tr.Font.Name = 'Tahoma'
        $tr.Font.Bold = $msoTrue
        $tr.Font.Size = $SizeTitle
        $tr.Font.Color.RGB = (RGB $Dark)
        $tr.ParagraphFormat.Alignment = $ppAlignCenter
    }
}

function Set-Notes($slide, [string]$text) {
    try {
        $slide.NotesPage.Shapes.Placeholders.Item(2).TextFrame.TextRange.Text = $text
    } catch {
        Write-Warning "Could not set notes on slide $($slide.SlideIndex)"
    }
}

function Add-Box($slide, $left, $top, $width, $height, $fillHex, $lineHex = $null) {
    $sh = $slide.Shapes.AddShape($msoShapeRoundedRectangle, (In $left), (In $top), (In $width), (In $height))
    $sh.Fill.Solid()
    $sh.Fill.ForeColor.RGB = (RGB $fillHex)
    if ($null -eq $lineHex) { $sh.Line.Visible = $msoFalse }
    else { $sh.Line.ForeColor.RGB = (RGB $lineHex); $sh.Line.Weight = 1 }
    $sh.Shadow.Visible = $msoFalse
    try { $sh.Adjustments.Item(1) = 0.08 } catch {}
    return $sh
}

function Add-TextBox($slide, $left, $top, $width, $height, [string]$text, $size = 14, $bold = $false, $colorHex = $Dark, $align = 1) {
    $l = In $left; $t = In $top; $w = In $width; $h = In $height
    $sh = $slide.Shapes.AddTextbox(1, $l, $t, $w, $h)
    $sh.TextFrame.AutoSize = 0
    $sh.TextFrame.WordWrap = $msoTrue
    $sh.TextFrame.MarginLeft = 0
    $sh.TextFrame.MarginRight = 0
    $sh.TextFrame.MarginTop = 0
    $sh.TextFrame.MarginBottom = 0
    $tr = $sh.TextFrame.TextRange
    $tr.Text = $text
    $tr.Font.Name = 'Tahoma'
    $tr.Font.Size = [int]$size
    $tr.Font.Bold = $(if ($bold) { $msoTrue } else { $msoFalse })
    $tr.Font.Color.RGB = (RGB $colorHex)
    $tr.ParagraphFormat.Alignment = $align
    $sh.Left = $l; $sh.Top = $t; $sh.Width = $w; $sh.Height = $h
    return $sh
}

function Add-Chip($slide, $left, $top, [string]$label) {
    if ($top -lt 1.35) { $top = 1.40 }
    # Wide enough for goal titles such as "Debuggable & observable"
    $width = [Math]::Max(2.8, [Math]::Min(8.0, ($label.Length * 0.12) + 0.6))
    $chip = Add-Box $slide $left $top $width 0.30 $Yellow
    $tb = Add-TextBox $slide ($left + 0.08) $top ($width - 0.16) 0.30 $label 11 $true $Dark $ppAlignLeft
    $tb.TextFrame.VerticalAnchor = $msoAnchorMiddle
}

function Add-Appear($slide, $shape, [bool]$withPrevious = $false) {
    # No animations — speaker advances slides only; keep call sites as documentation of visual groups.
    return
}

function Set-HyperlinkRange($textRange, [int]$start1Based, [int]$length, [string]$url) {
    $range = $textRange.Characters($start1Based, $length)
    $range.ActionSettings(1).Hyperlink.Address = $url
    $range.Font.Name = 'Tahoma'
    $range.Font.Underline = $msoTrue
    $range.Font.Color.RGB = (RGB $Mid)
}

function Set-HyperlinkByLabel($textRange, [string]$label, [string]$url, [switch]$Last) {
    $text = $textRange.Text
    $idx = if ($Last) { $text.LastIndexOf($label) } else { $text.IndexOf($label) }
    if ($idx -lt 0) { return $false }
    Set-HyperlinkRange $textRange ($idx + 1) $label.Length $url
    return $true
}

function Add-C4Box($slide, $left, $top, $width, $height, [string]$name, [string]$kind, $fillHex, $nameHex, $kindHex) {
    $sh = $slide.Shapes.AddShape($msoShapeRoundedRectangle, (In $left), (In $top), (In $width), (In $height))
    $sh.Fill.Solid()
    $sh.Fill.ForeColor.RGB = (RGB $fillHex)
    $sh.Line.ForeColor.RGB = (RGB $Dark)
    $sh.Line.Weight = 1.25
    $sh.Shadow.Visible = $msoFalse
    try { $sh.Adjustments.Item(1) = 0.12 } catch {}
    $tf = $sh.TextFrame
    $tf.MarginLeft = 4
    $tf.MarginRight = 4
    $tf.MarginTop = 3
    $tf.MarginBottom = 3
    $tf.VerticalAnchor = $msoAnchorMiddle
    $tf.WordWrap = $msoTrue
    $tr = $tf.TextRange
    $tr.Text = "$name`r$kind"
    $tr.ParagraphFormat.Alignment = $ppAlignCenter
    $tr.Font.Name = 'Tahoma'
    $p1 = $tr.Paragraphs(1)
    $p1.Font.Size = 10
    $p1.Font.Bold = $msoTrue
    $p1.Font.Color.RGB = (RGB $nameHex)
    if ($tr.Paragraphs().Count -ge 2) {
        $p2 = $tr.Paragraphs(2)
        $p2.Font.Size = 7
        $p2.Font.Bold = $msoFalse
        $p2.Font.Italic = $msoTrue
        $p2.Font.Color.RGB = (RGB $kindHex)
    }
    return $sh
}

function Add-C4ArrowRight($slide, $left, $top, $width, $height, [string]$label) {
    $arrow = $slide.Shapes.AddShape($msoShapeRightArrow, (In $left), (In ($top + ($height * 0.25))), (In $width), (In ($height * 0.50)))
    $arrow.Fill.Solid()
    $arrow.Fill.ForeColor.RGB = (RGB $Dark)
    $arrow.Line.Visible = $msoFalse
    $arrow.Shadow.Visible = $msoFalse
    $tb = Add-TextBox $slide $left ($top - 0.16) $width 0.18 $label 7 $true $Mid $ppAlignCenter
    return @{ Arrow = $arrow; Label = $tb }
}

function Add-C4ArrowLeft($slide, $left, $top, $width, $height, [string]$label) {
    $arrow = $slide.Shapes.AddShape($msoShapeLeftArrow, (In $left), (In ($top + ($height * 0.25))), (In $width), (In ($height * 0.50)))
    $arrow.Fill.Solid()
    $arrow.Fill.ForeColor.RGB = (RGB $Dark)
    $arrow.Line.Visible = $msoFalse
    $arrow.Shadow.Visible = $msoFalse
    $tb = Add-TextBox $slide $left ($top - 0.16) $width 0.18 $label 7 $true $Mid $ppAlignCenter
    return @{ Arrow = $arrow; Label = $tb }
}

function Add-LabeledDownArrow($slide, $centerX, $top, $height, [string]$label, $maxRight = $null) {
    $arrowW = 0.16
    $arrow = $slide.Shapes.AddShape($msoShapeDownArrow, (In ($centerX - ($arrowW / 2.0))), (In $top), (In $arrowW), (In $height))
    $arrow.Fill.Solid()
    $arrow.Fill.ForeColor.RGB = (RGB $Dark)
    $arrow.Line.Visible = $msoFalse
    $arrow.Shadow.Visible = $msoFalse
    # Label always to the right of the arrow, single line
    $labelL = $centerX + ($arrowW / 2.0) + 0.03
    $labelW = 0.95
    if ($null -ne $maxRight) { $labelW = [Math]::Max(0.40, [Math]::Min($labelW, $maxRight - $labelL)) }
    $tb = Add-TextBox $slide $labelL $top $labelW $height $label 7 $true $Mid $ppAlignLeft
    $tb.TextFrame.VerticalAnchor = $msoAnchorMiddle
    $tb.TextFrame.WordWrap = $msoFalse
    return @{ Arrow = $arrow; Label = $tb }
}

function Add-C4Database($slide, $left, $top, $width, $height, [string]$name, [string]$kind) {
    # Cylinder / can shape = C4 database symbol
    $sh = $slide.Shapes.AddShape($msoShapeCan, (In $left), (In $top), (In $width), (In $height))
    $sh.Fill.Solid()
    $sh.Fill.ForeColor.RGB = (RGB $White)
    $sh.Line.ForeColor.RGB = (RGB $Dark)
    $sh.Line.Weight = 1.25
    $sh.Shadow.Visible = $msoFalse
    $tf = $sh.TextFrame
    $tf.MarginLeft = 4
    $tf.MarginRight = 4
    $tf.MarginTop = 8
    $tf.MarginBottom = 4
    $tf.VerticalAnchor = $msoAnchorMiddle
    $tf.WordWrap = $msoTrue
    $tr = $tf.TextRange
    $tr.Text = "$name`r$kind"
    $tr.ParagraphFormat.Alignment = $ppAlignCenter
    $tr.Font.Name = 'Tahoma'
    $p1 = $tr.Paragraphs(1)
    $p1.Font.Size = 10
    $p1.Font.Bold = $msoTrue
    $p1.Font.Color.RGB = (RGB $Dark)
    if ($tr.Paragraphs().Count -ge 2) {
        $p2 = $tr.Paragraphs(2)
        $p2.Font.Size = 7
        $p2.Font.Bold = $msoFalse
        $p2.Font.Italic = $msoTrue
        $p2.Font.Color.RGB = (RGB $Mid)
    }
    return $sh
}

function Add-GatewayBackendDiagram($slide, $left, $top, $width, $height) {
    # C4: Partner/Portal -> Gateway (REST|SOAP|REST) -> Backend (mTLS each) -> PostgreSQL
    $innerW = $width
    $centerX = $left + ($innerW / 2.0)
    $maxRight = $left + $width
    $gap = 0.08
    $colGap = 0.14
    $cols = 3
    $natural = 0.40 + 0.22 + 0.40 + 0.22 + 0.40 + 0.22 + 0.50 + (6 * $gap)
    $scale = [Math]::Min(1.0, $height / $natural)
    $extH = 0.40 * $scale
    $boxH = 0.40 * $scale
    $arrowH = 0.22 * $scale
    $colW = ($innerW - (($cols - 1) * $colGap)) / $cols
    $colLeft = @(0..($cols - 1) | ForEach-Object { $left + ($_ * ($colW + $colGap)) })
    $colCx = @($colLeft | ForEach-Object { $_ + ($colW / 2.0) })
    $colLabelMax = @(
        ($colLeft[0] + $colW + ($colGap * 0.5)),
        ($colLeft[1] + $colW + ($colGap * 0.5)),
        $maxRight
    )
    $extNames = @('Partner', 'Partner', 'Portal')
    $inLabels = @('REST', 'SOAP', 'REST')

    $y = $top
    $exts = @()
    for ($i = 0; $i -lt $cols; $i++) {
        $exts += ,(Add-C4Box $slide $colLeft[$i] $y $colW $extH $extNames[$i] '[External]' $White $Dark $Mid)
    }
    $y = $y + $extH + $gap
    $inArrows = @()
    for ($i = 0; $i -lt $cols; $i++) {
        $inArrows += ,(Add-LabeledDownArrow $slide $colCx[$i] $y $arrowH $inLabels[$i] $colLabelMax[$i])
    }
    $y = $y + $arrowH + $gap
    $gws = @()
    for ($i = 0; $i -lt $cols; $i++) {
        $gws += ,(Add-C4Box $slide $colLeft[$i] $y $colW $boxH 'Gateway' '[Component]' $Yellow $Dark $Dark)
    }
    $y = $y + $boxH + $gap
    $mtlsArrows = @()
    for ($i = 0; $i -lt $cols; $i++) {
        $mtlsArrows += ,(Add-LabeledDownArrow $slide $colCx[$i] $y $arrowH 'mTLS' $colLabelMax[$i])
    }
    $y = $y + $arrowH + $gap
    $rs = Add-C4Box $slide $left $y $innerW $boxH 'Backend' '[Component]' $Dark $Yellow $White
    $y = $y + $boxH + $gap
    $a3 = Add-LabeledDownArrow $slide $centerX $y $arrowH 'JDBC' $maxRight

    $y = $y + $arrowH + $gap
    $dbH = [Math]::Max(0.45 * $scale, ($top + $height) - $y)
    $dbW = [Math]::Min($innerW * 0.72, 2.20)
    $dbL = $left + (($innerW - $dbW) / 2.0)
    $db = Add-C4Database $slide $dbL $y $dbW $dbH 'PostgreSQL' '[Database]'

    foreach ($sh in $exts) { Add-Appear $slide $sh | Out-Null }
    foreach ($a in $inArrows) {
        Add-Appear $slide $a.Arrow $true | Out-Null
        Add-Appear $slide $a.Label $true | Out-Null
    }
    foreach ($sh in $gws) { Add-Appear $slide $sh | Out-Null }
    foreach ($a in $mtlsArrows) {
        Add-Appear $slide $a.Arrow $true | Out-Null
        Add-Appear $slide $a.Label $true | Out-Null
    }
    Add-Appear $slide $rs | Out-Null
    Add-Appear $slide $a3.Arrow $true | Out-Null
    Add-Appear $slide $a3.Label $true | Out-Null
    Add-Appear $slide $db $true | Out-Null
    return @{ Externals = $exts; Gateways = $gws; Server = $rs; Db = $db }
}

function Add-TrustBoundaryCard($slide, $left, $top, $width, $height) {
    # Match Add-Card title/body geometry so columns align with other card slides
    $card = Add-Box $slide $left $top $width $height $Light
    $pad = 0.22
    $titleH = 0.55
    $titleTop = $top + $pad
    $title = Add-TextBox $slide ($left + $pad) $titleTop ($width - 2 * $pad) $titleH 'Trust boundary' $SizeColumnTitle $true $Dark $ppAlignLeft
    $bodyTop = $titleTop + $titleH + 0.05
    $bodyH = 1.15
    $bodyText = 'Partners and channels talk only to Gateways — never to the resource server API. Only Petclinic Gateways reach the resource server (mTLS).'
    $body = Add-TextBox $slide ($left + $pad) $bodyTop ($width - 2 * $pad) $bodyH $bodyText $SizeColumnBody $false $Mid $ppAlignLeft
    $diagTop = $bodyTop + $bodyH + 0.10
    $diagH = ($top + $height) - $diagTop - $pad
    $diag = Add-GatewayBackendDiagram $slide ($left + $pad) $diagTop ($width - 2 * $pad) $diagH
    Add-Appear $slide $card | Out-Null
    Add-Appear $slide $title $true | Out-Null
    Add-Appear $slide $body $true | Out-Null
    return @{ Card = $card; Title = $title; Body = $body; Diagram = $diag }
}

function Get-ThreeColumnLayout {
    $marginL = 0.52
    $gapX = 0.22
    $cols = 3
    $cardW = (13.333 - (2 * $marginL) - (($cols - 1) * $gapX)) / $cols
    $top0 = 1.78
    $bottom = 6.60
    $cardH = $bottom - $top0
    $lefts = @(0..($cols - 1) | ForEach-Object { $marginL + ($_ * ($cardW + $gapX)) })
    return @{
        CardW = $cardW
        Top = $top0
        CardH = $cardH
        Lefts = $lefts
    }
}

# Light borderless card + left title/body (no empty yellow discs)
function Add-Card($slide, $left, $top, $width, $height, [string]$title, [string]$body) {
    $card = Add-Box $slide $left $top $width $height $Light
    $pad = 0.22
    $titleH = 0.55
    $titleTop = $top + $pad
    $t = Add-TextBox $slide ($left + $pad) $titleTop ($width - 2 * $pad) $titleH $title $SizeColumnTitle $true $Dark $ppAlignLeft

    $bodyTop = $titleTop + $titleH + 0.05
    $bodyH = [Math]::Max(0.5, ($top + $height) - $bodyTop - $pad)
    $b = Add-TextBox $slide ($left + $pad) $bodyTop ($width - 2 * $pad) $bodyH $body $SizeColumnBody $false $Mid $ppAlignLeft

    return @{ Card = $card; Title = $t; Body = $b }
}

function Add-CardGrid($slide, [array]$items, [double]$top0 = 2.05, [double]$bottom = 6.60) {
    $list = @($items)
    $slots = if ($list.Count -le 3) { 3 } else { 6 }
    while ($list.Count -lt $slots) { $list += @{ t = ''; d = '' } }

    $cols = 3
    $rows = [int]($slots / 3)
    $marginL = 0.52
    $gapX = 0.22
    $gapY = 0.20
    $cardW = (13.333 - (2 * $marginL) - (($cols - 1) * $gapX)) / $cols
    $cardH = ($bottom - $top0 - (($rows - 1) * $gapY)) / $rows

    $all = @()
    for ($i = 0; $i -lt $slots; $i++) {
        $col = $i % $cols
        $row = [math]::Floor($i / $cols)
        $left = $marginL + $col * ($cardW + $gapX)
        $top = $top0 + $row * ($cardH + $gapY)
        $item = $list[$i]
        $title = ''; $body = ''
        if ($item -is [hashtable]) {
            if ($item.ContainsKey('t')) { $title = [string]$item.t }
            if ($item.ContainsKey('d')) { $body = [string]$item.d }
        }
        $card = Add-Card $slide $left $top $cardW $cardH $title $body
        Add-Appear $slide $card.Card | Out-Null
        Add-Appear $slide $card.Title $true | Out-Null
        Add-Appear $slide $card.Body $true | Out-Null
        $all += $card
    }
    return $all
}

# MR catalog for Working now footers (CRT-1: stripped; "Initial backend implementation for/with" stripped)
$script:MrCatalog = @{
    1  = 'Sale and Contact REST APIs'
    2  = 'Sale and Contact GraphQL queries'
    3  = 'Sale and Contact GraphQL queries'
    4  = 'Cross-table GraphQL mutation'
    5  = 'GraphQL error mapping'
    6  = 'Relations with JPA'
    7  = 'Relations with JPA'
    8  = 'Non-null by default with @NullMarked'
    9  = 'Optional embedding Address on entity Contact'
    10 = 'Embedding collection with Option elements on entity Sale'
    11 = 'README with an executable command register'
    12 = 'Replace HSQLDB with PostgreSQL and Testcontainers'
    13 = 'Complex queries with QueryDSL'
    14 = 'Add type-safe GraphqlBuilder'
}
$script:MrUrlBase = 'https://github.com/robertbruckbauer/petclinic/pull'

# Build footer lines: "Title (!2&!3)" grouping identical titles; returns text + per-!N link targets
function Format-MrFooter([int[]]$ids) {
    $groups = [System.Collections.Generic.List[object]]::new()
    foreach ($id in $ids) {
        $mt = [string]$script:MrCatalog[$id]
        if ([string]::IsNullOrEmpty($mt)) { $mt = "Merge request !$id" }
        if ($mt.Length -gt 0) {
            $mt = $mt.Substring(0, 1).ToUpperInvariant() + $mt.Substring(1)
        }
        $found = $null
        foreach ($g in $groups) {
            if ($g.title -eq $mt) { $found = $g; break }
        }
        if ($null -eq $found) {
            $groups.Add([pscustomobject]@{ title = $mt; ids = [System.Collections.Generic.List[int]]::new() })
            $found = $groups[$groups.Count - 1]
        }
        $found.ids.Add($id)
    }
    $lines = @()
    $links = @()
    foreach ($g in $groups) {
        $refs = @($g.ids | ForEach-Object { "!$_" }) -join '&'
        $lines += "$($g.title) ($refs)"
        foreach ($id in $g.ids) {
            $links += @{ l = "!$id"; u = "$($script:MrUrlBase)/$id" }
        }
    }
    return @{ Text = ($lines -join "`r"); Links = $links }
}

# Small title-only cards (wrapping multi-line titles, no body). Pads to 3/6/9/12 slots.
# Item: string, or @{ t = '...'; mrs = @(1,2,3) }  — mrs become titled footer lines with (!N) links
function Add-TitleOnlyCardGrid($slide, [array]$items) {
    $parsed = @()
    foreach ($item in @($items)) {
        $title = ''
        $links = @()
        $footerText = ''
        if ($item -is [hashtable]) {
            if ($item.ContainsKey('t')) { $title = [string]$item.t }
            $mrIds = @()
            if ($item.ContainsKey('mrs') -and $null -ne $item.mrs) {
                foreach ($id in @($item.mrs)) { $mrIds += [int]$id }
            } elseif ($item.ContainsKey('links') -and $null -ne $item.links) {
                # legacy: @{ l = '!13'; u = '...' } → extract id
                foreach ($lnk in @($item.links)) {
                    if ($lnk -is [hashtable] -and $lnk.ContainsKey('l') -and ([string]$lnk.l) -match '^!(\d+)$') {
                        $mrIds += [int]$Matches[1]
                    }
                }
            }
            if ($mrIds.Count -gt 0) {
                $footer = Format-MrFooter $mrIds
                $footerText = $footer.Text
                $links = @($footer.Links)
            }
        } else {
            $title = [string]$item
        }
        if ($footerText -ne '' -and $title -ne '') {
            $title = $title + "`r`r" + $footerText
        }
        $parsed += @{ t = $title; links = $links; hasFooter = ($links.Count -gt 0) }
    }
    $n = $parsed.Count
    $slots = if ($n -le 3) { 3 } elseif ($n -le 6) { 6 } elseif ($n -le 9) { 9 } else { 12 }
    while ($parsed.Count -lt $slots) { $parsed += @{ t = ''; links = @(); hasFooter = $false } }

    $cols = 3
    $rows = [int]($slots / 3)
    $marginL = 0.52
    $gapX = 0.18
    $gapY = 0.16
    $cardW = (13.333 - (2 * $marginL) - (($cols - 1) * $gapX)) / $cols
    $top0 = 1.55
    $bottom = 6.60
    $cardH = ($bottom - $top0 - (($rows - 1) * $gapY)) / $rows
    $pad = 0.16
    $fontSize = $SizeSmallCard
    $footerFontSize = 9

    $all = @()
    for ($i = 0; $i -lt $slots; $i++) {
        $col = $i % $cols
        $row = [math]::Floor($i / $cols)
        $left = $marginL + $col * ($cardW + $gapX)
        $top = $top0 + $row * ($cardH + $gapY)
        $entry = $parsed[$i]
        $title = $entry.t
        $card = Add-Box $slide $left $top $cardW $cardH $Light
        $t = $null
        if ($title -ne '') {
            $t = Add-TextBox $slide ($left + $pad) ($top + $pad) ($cardW - 2 * $pad) ($cardH - 2 * $pad) $title $fontSize $true $Dark $ppAlignLeft
            $t.TextFrame.WordWrap = $msoTrue
            $t.TextFrame.VerticalAnchor = $msoAnchorTop
            if ($entry.hasFooter) {
                $tr = $t.TextFrame.TextRange
                $paraCount = $tr.Paragraphs().Count
                # First footer paragraph is after blank spacer; style all trailing footer paras
                $footerStart = 2
                for ($p = $footerStart; $p -le $paraCount; $p++) {
                    $para = $tr.Paragraphs($p)
                    if ($p -eq $footerStart) { $para.ParagraphFormat.SpaceBefore = 6 }
                    $para.Font.Size = $footerFontSize
                    $para.Font.Bold = $msoFalse
                    $para.Font.Color.RGB = (RGB $Mid)
                }
                foreach ($lnk in @($entry.links)) {
                    $null = Set-HyperlinkByLabel $tr $lnk.l $lnk.u -Last
                    $idx = $tr.Text.LastIndexOf($lnk.l)
                    if ($idx -ge 0) {
                        $lr = $tr.Characters($idx + 1, $lnk.l.Length)
                        $lr.Font.Size = $footerFontSize
                        $lr.Font.Bold = $msoFalse
                    }
                }
            }
        }
        Add-Appear $slide $card | Out-Null
        if ($null -ne $t) { Add-Appear $slide $t $true | Out-Null }
        $all += @{ Card = $card; Title = $t }
    }
    return $all
}

# Today's journey chevron timeline
function Add-JourneyTimeline($slide, [array]$stops, [int]$highlightStep = 0) {
    $n = $stops.Count
    $marginL = 0.52
    $marginR = 0.52
    $gap = 0.18
    $chipH = 1.15
    $chipY = 2.55
    $usable = 13.333 - $marginL - $marginR
    $chipW = ($usable - (($n - 1) * $gap)) / $n
    for ($i = 0; $i -lt $n; $i++) {
        $stop = $stops[$i]
        $x = $marginL + ($i * ($chipW + $gap))
        $sh = $slide.Shapes.AddShape($msoShapeChevron, (In $x), (In $chipY), (In $chipW), (In $chipH))
        $sh.Fill.Solid()
        $sh.Line.Visible = $msoFalse
        $active = ($highlightStep -gt 0 -and $stop.n -eq $highlightStep)
        if ($active) {
            $sh.Fill.ForeColor.RGB = (RGB $Yellow)
            $numColor = $Dark
        } else {
            $sh.Fill.ForeColor.RGB = (RGB $Dark)
            $numColor = $Yellow
        }
        $inset = 0.55
        $tf = $sh.TextFrame
        $tf.MarginLeft = (In $inset)
        $tf.MarginRight = 0
        $tf.MarginTop = 0
        $tf.MarginBottom = 0
        $tf.VerticalAnchor = $msoAnchorMiddle
        $tf.TextRange.Text = "$($stop.n)"
        $tf.TextRange.Font.Name = 'Tahoma'
        $tf.TextRange.Font.Size = 36
        $tf.TextRange.Font.Bold = $msoTrue
        $tf.TextRange.Font.Color.RGB = (RGB $numColor)
        $tf.TextRange.ParagraphFormat.Alignment = $ppAlignLeft
        Add-Appear $slide $sh | Out-Null

        $cap = Add-TextBox $slide ($x + 0.10) 3.95 ($chipW - 0.20) 2.20 "$($stop.title)`r$($stop.sub)" $SizeColumnTitle $true $Dark $ppAlignLeft
        $tr = $cap.TextFrame.TextRange
        $tr.Paragraphs(1).Font.Size = $SizeColumnTitle
        $tr.Paragraphs(1).Font.Bold = $msoTrue
        $tr.Paragraphs(1).Font.Color.RGB = (RGB $Dark)
        $tr.Paragraphs(1).ParagraphFormat.SpaceAfter = 6
        if ($tr.Paragraphs().Count -ge 2) {
            $tr.Paragraphs(2).Font.Size = $SizeColumnBody
            $tr.Paragraphs(2).Font.Bold = $msoFalse
            $tr.Paragraphs(2).Font.Color.RGB = (RGB $Mid)
        }
        Add-Appear $slide $cap $true | Out-Null
    }
}

function Get-JourneyStops {
    return @(
        @{ n = 1; title = 'Architecture drivers'; sub = 'Scalability and resilience, avoid model debt, external APIs with use-case semantics' },
        @{ n = 2; title = 'Petclinic goals'; sub = 'Dual scale, ISP, resource server, monorepo, lean code, spec driven, debuggable, observable' },
        @{ n = 3; title = 'Petclinic in practice'; sub = 'This repository, arc42, AI as a colleague, agile development' }
    )
}

function Add-TodaysJourneySlide($pres, [string]$notes, [int]$highlightStep = 0) {
    $s = Add-SlideFromLayout $pres 'Title only'
    Set-TitleText $s "Today's journey"
    Add-JourneyTimeline $s (Get-JourneyStops) $highlightStep
    Set-Notes $s $notes
    return $s
}

# Two equal columns, no arrow (closing evidence compare)
function Add-TwoColumnCompare(
    $slide,
    [string]$leftTitle,
    [string]$leftBody,
    [string]$rightTitle,
    [string]$rightBody
) {
    $colW = 5.95
    $leftL = 0.52
    $rightL = 6.87
    $titleT = 1.50
    $panelT = 2.05
    $panelH = 4.35
    $pad = 0.20

    $null = Add-TextBox $slide $leftL $titleT $colW 0.45 $leftTitle 18 $true $Mid $ppAlignLeft
    $leftPanel = Add-Box $slide $leftL $panelT $colW $panelH $Light
    $null = Add-TextBox $slide ($leftL + $pad) ($panelT + $pad) ($colW - 2 * $pad) ($panelH - 2 * $pad) $leftBody 14 $false $Mid $ppAlignLeft
    Add-Appear $slide $leftPanel | Out-Null

    $null = Add-TextBox $slide $rightL $titleT $colW 0.45 $rightTitle 18 $true $Dark $ppAlignLeft
    $rightPanel = Add-Box $slide $rightL $panelT $colW $panelH $PaleY
    $null = Add-TextBox $slide ($rightL + $pad) ($panelT + $pad) ($colW - 2 * $pad) ($panelH - 2 * $pad) $rightBody 14 $false $Dark $ppAlignLeft
    Add-Appear $slide $rightPanel | Out-Null
}

function Add-CodeBlock($slide, $left, $top, $width, $height, [string]$label, [string]$code, [int]$fontSize = $SizeCode) {
    # Editor-window chrome: sharp edges, yellow gutter, charcoal title line — not a card.
    # Full-width template: Add-CodeFragment. Side-by-side: Add-TwoColumnCode.
    $accentW = 0.10
    $titleH = 0.36
    $padX = 0.14
    $padY = 0.10
    $bodyL = $left + $accentW
    $bodyW = $width - $accentW

    $accent = $slide.Shapes.AddShape($msoShapeRectangle, (In $left), (In $top), (In $accentW), (In $height))
    $accent.Fill.Solid()
    $accent.Fill.ForeColor.RGB = (RGB $Yellow)
    $accent.Line.Visible = $msoFalse
    $accent.Shadow.Visible = $msoFalse

    $titleBar = $slide.Shapes.AddShape($msoShapeRectangle, (In $bodyL), (In $top), (In $bodyW), (In $titleH))
    $titleBar.Fill.Solid()
    $titleBar.Fill.ForeColor.RGB = (RGB $Dark)
    $titleBar.Line.Visible = $msoFalse
    $titleBar.Shadow.Visible = $msoFalse

    $titleTb = Add-TextBox $slide ($bodyL + $padX) $top ($bodyW - 2 * $padX) $titleH $label $SizeColumnTitle $true $Yellow $ppAlignLeft
    $titleTb.TextFrame.VerticalAnchor = $msoAnchorMiddle
    $titleTb.TextFrame.TextRange.Font.Name = 'Consolas'

    $codeT = $top + $titleH
    $codeH = $height - $titleH
    $body = $slide.Shapes.AddShape($msoShapeRectangle, (In $bodyL), (In $codeT), (In $bodyW), (In $codeH))
    $body.Fill.Solid()
    $body.Fill.ForeColor.RGB = (RGB $White)
    $body.Line.ForeColor.RGB = (RGB $Dark)
    $body.Line.Weight = 1.25
    $body.Shadow.Visible = $msoFalse

    $tb = Add-TextBox $slide ($bodyL + $padX) ($codeT + $padY) ($bodyW - 2 * $padX) ($codeH - 2 * $padY) $code $fontSize $false $Dark $ppAlignLeft
    $tb.TextFrame.WordWrap = $msoTrue
    $tr = $tb.TextFrame.TextRange
    $tr.Font.Name = 'Consolas'
    $tr.ParagraphFormat.SpaceWithin = 1.0
    $tr.ParagraphFormat.SpaceBefore = 0
    $tr.ParagraphFormat.SpaceAfter = 0

    Add-Appear $slide $accent | Out-Null
    Add-Appear $slide $titleBar $true | Out-Null
    Add-Appear $slide $titleTb $true | Out-Null
    Add-Appear $slide $body $true | Out-Null
    Add-Appear $slide $tb $true | Out-Null
    return @{ Accent = $accent; Title = $titleBar; Body = $body; Code = $tb }
}

# Editable Consolas fragment under the title (template used by Repository structure).
# No chrome title/frame border; block is centered in the content area.
function Add-CodeFragment($slide, [string]$code, [int]$fontSize = $SizeCode) {
    $areaL = 0.52
    $areaT = 1.20
    $areaW = 12.28
    $areaH = 5.20
    $pad = 0.28

    $tb = Add-TextBox $slide $areaL $areaT $areaW $areaH $code $fontSize $false $Dark $ppAlignLeft
    $tb.Fill.Solid()
    $tb.Fill.ForeColor.RGB = (RGB $White)
    $tb.Line.Visible = $msoFalse
    $tb.Shadow.Visible = $msoFalse
    $tb.TextFrame.WordWrap = $msoFalse
    $tb.TextFrame.MarginLeft = (In $pad)
    $tb.TextFrame.MarginRight = (In $pad)
    $tb.TextFrame.MarginTop = (In $pad)
    $tb.TextFrame.MarginBottom = (In $pad)
    $tr = $tb.TextFrame.TextRange
    $tr.Font.Name = 'Consolas'
    $tr.ParagraphFormat.SpaceWithin = 1.15
    $tr.ParagraphFormat.SpaceBefore = 0
    $tr.ParagraphFormat.SpaceAfter = 0

    $textW = [Math]::Max(1.0, ($tr.BoundWidth / 72.0) + (2 * $pad))
    $textH = [Math]::Max(1.0, ($tr.BoundHeight / 72.0) + (2 * $pad))
    $w = [Math]::Min($areaW, $textW)
    $h = [Math]::Min($areaH, $textH)
    $left = $areaL + (($areaW - $w) / 2.0)
    $top = $areaT + (($areaH - $h) / 2.0)
    $tb.Left = (In $left)
    $tb.Top = (In $top)
    $tb.Width = (In $w)
    $tb.Height = (In $h)

    Add-Appear $slide $tb | Out-Null
    return @{ Code = $tb }
}

function Add-TwoColumnCode($slide, [string]$leftLabel, [string]$leftCode, [string]$rightLabel, [string]$rightCode) {
    $colW = 5.95
    $leftL = 0.52
    $rightL = 6.87
    $top = 1.10
    $height = 4.90
    $null = Add-CodeBlock $slide $leftL $top $colW $height $leftLabel $leftCode
    $null = Add-CodeBlock $slide $rightL $top $colW $height $rightLabel $rightCode
}

function Add-QuoteCaption($slide, $left, $top, $width, $height, [string]$text) {
    $barW = 0.08
    $bar = $slide.Shapes.AddShape($msoShapeRectangle, (In $left), (In $top), (In $barW), (In $height))
    $bar.Fill.Solid()
    $bar.Fill.ForeColor.RGB = (RGB $Yellow)
    $bar.Line.Visible = $msoFalse
    $bar.Shadow.Visible = $msoFalse

    $tb = Add-TextBox $slide ($left + $barW + 0.10) $top ($width - $barW - 0.10) $height $text $SizeQuote $false $Mid $ppAlignLeft
    $tb.TextFrame.VerticalAnchor = $msoAnchorMiddle
    $tb.TextFrame.WordWrap = $msoTrue
    $tr = $tb.TextFrame.TextRange
    $tr.Font.Name = 'Tahoma'
    $tr.Font.Italic = $msoTrue
    Add-Appear $slide $bar | Out-Null
    Add-Appear $slide $tb $true | Out-Null
    return @{ Bar = $bar; Text = $tb }
}

# Numbered goals list (digit inside yellow disc; no chip)
function Add-NumberedGoalList($slide, [array]$goals) {
    # Start where the former GOALS chip sat (no chip on this slide)
    $startY = 1.20
    $discSize = 0.42
    $bodyW = 11.5
    # Fit N goals above footer (~6.60"); keep a stable pitch for ≤5
    $pitch = if ($goals.Count -le 5) { 0.95 } else { [Math]::Min(0.95, (6.40 - $startY - $discSize) / [Math]::Max(1, $goals.Count - 1)) }
    for ($i = 0; $i -lt $goals.Count; $i++) {
        $n = $i + 1
        $y = $startY + ($i * $pitch)
        $g = $goals[$i]

        # Same Top/Height for disc and text so the number sits at the same height as the label
        $disc = $slide.Shapes.AddShape($msoShapeOval, (In 0.52), (In $y), (In $discSize), (In $discSize))
        $disc.Fill.Solid()
        $disc.Fill.ForeColor.RGB = (RGB $Yellow)
        $disc.Line.Visible = $msoFalse
        $tf = $disc.TextFrame
        $tf.MarginLeft = 0; $tf.MarginRight = 0; $tf.MarginTop = 0; $tf.MarginBottom = 0
        $tf.VerticalAnchor = $msoAnchorMiddle
        $tf.WordWrap = $msoFalse
        $tf.TextRange.Text = "$n"
        $tf.TextRange.Font.Name = 'Tahoma'
        $tf.TextRange.Font.Size = 14
        $tf.TextRange.Font.Bold = $msoTrue
        $tf.TextRange.Font.Color.RGB = (RGB $Dark)
        $tf.TextRange.ParagraphFormat.Alignment = $ppAlignCenter

        $label = "$($g.label): "
        $full = $label + $g.body
        $body = Add-TextBox $slide 1.15 $y $bodyW $discSize $full 15 $false $Dark $ppAlignLeft
        $body.TextFrame.VerticalAnchor = $msoAnchorMiddle
        $body.TextFrame.WordWrap = $msoTrue
        $bt = $body.TextFrame.TextRange
        $bt.Characters(1, $label.Length).Font.Bold = $msoTrue
        if ($full.Length -gt $label.Length) {
            $bt.Characters($label.Length + 1, $full.Length - $label.Length).Font.Bold = $msoFalse
        }

        Add-Appear $slide $disc | Out-Null
        Add-Appear $slide $body $true | Out-Null
    }
}

Write-Host 'Starting PowerPoint...'
$ppt = New-Object -ComObject PowerPoint.Application
$ppt.Visible = $msoTrue

Write-Host 'Creating presentation from template...'
$pres = $ppt.Presentations.Add()
$pres.ApplyTemplate($TemplatePath)
while ($pres.Slides.Count -gt 0) { $pres.Slides.Item(1).Delete() }
Remove-HeavyLayouts $pres

# ========== SLIDE 1: Title ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Petclinic architecture deep-dive'
$null = Add-TextBox $s 1.0 2.6 11.3 0.55 'Technical architecture for decision support' 20 $false $Mid $ppAlignCenter
$null = Add-TextBox $s 1.0 3.3 11.3 0.5 'Petclinic prototype — challenges, goals, and what already works' 16 $false $Dark $ppAlignCenter
Set-Notes $s @"
Meeting-Ziel: Petclinic-Architektur als Prototyp vorstellen (Entscheidungshilfe für Muster und Liefermodell).
Technischer Deep-Dive. Folienfläche Englisch, Notizen Deutsch.
Quelle Architektur: arc42/ in diesem Repository.
Ehrlich bleiben zu Prototyp-Lücken (Gateway leer, OpenTelemetry nicht verdrahtet, Sale/Permission-Split nicht kodiert).
"@

# ========== SLIDE 2: Agenda (chevrons) ==========
$s = Add-TodaysJourneySlide $pres "Drei Stationen. Timing: Herausforderungen ~8 Min, Ziele+Architektur ~20 Min, Prototyp+Diskussion ~12 Min." 1

# ========== Challenge 1 ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Challenge 1: Scalability and resilience'
Add-Chip $s 0.52 1.20 'DRIVERS'
$null = Add-CardGrid $s @(
    @{ t = 'Growing dependency'; d = 'A register is the single source of truth, so more and more registers and digital services depend on it. When it slows down or fails, the digital processes built on it slow down or stop as well.' },
    @{ t = 'Vertical ceiling'; d = 'A register manages information for the long term, so data volume and access keep growing. A classic monolith scales mainly by bigger boxes, and that ceiling shows under peak load and growth.' },
    @{ t = 'Reporting hurts operations'; d = 'As a register grows, digital services need more reports and analyses from it. Large queries then compete with daily transactions for the same database: response times can rise, locks can build up, and the register may become unavailable to the services that rely on it.' }
) 2.05 5.90
$null = Add-QuoteCaption $s 0.52 6.08 12.3 0.65 'Reliable digital processes arise from reliable data products.'
Set-Notes $s @"
Einstieg: Im Behördenumfeld bilden Register wie Melderegister, Führerscheinregister oder Vereinsregister die Grundlage einer vernetzten Verwaltung. Je besser die Vernetzung gelingt, desto mehr hängt an jedem einzelnen Register.
Wachsende Abhängigkeit: Digitale Services führen Informationen aus mehreren Registern zusammen. Fällt eines aus, fehlt es in allen diesen Prozessen.
Vertikale Grenze: Ein Register wird langfristig betrieben. Die Kapazität muss deshalb über den heutigen Bedarf hinaus mitwachsen können.
Reporting: Ein mögliches Problem, kein Befund. Es entsteht mit dem Erfolg des Registers, weil digitale Dienste immer mehr Auswertungen brauchen.
Brücke zur Lösung (Ziel 2, Scalability by design): Dual Scaling — Backend vertikal (wenige fette Instanzen), Gateways horizontal.
Ehrlich bleiben: Die vertikale Skalierung des Backends wird nicht aufgegeben; horizontale Elastizität sitzt an den Gateways.
"@

# ========== Challenge 2 ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Challenge 2: Consistent model, stable contracts'
Add-Chip $s 0.52 1.20 'DRIVERS'
$null = Add-CardGrid $s @(
    @{ t = 'Consistent truth'; d = 'A register must hold the truth consistently. Copies in spreadsheets, side systems, and redundant fields drift apart. Then nobody can say which value is valid, and every correction has to be repeated in several places.' },
    @{ t = 'Clear responsibility'; d = 'Each data product needs a clear domain responsibility. When one model serves several domains, ownership blurs: every change needs several parties, and data of other domains is kept as a second, outdated copy.' },
    @{ t = 'Bounded data products'; d = 'Reliable data needs clearly bounded data products. Without boundaries, generic structures absorb every new meaning: rules cannot be enforced, internals leak into interfaces, and the model becomes hard to change.' }
) 2.05 5.90
$null = Add-QuoteCaption $s 0.52 6.08 12.3 0.65 'The backend model follows the domain boundaries and ubiquitous language, which may differ from the API contracts. Refactor it as needed without breaking them.'
Set-Notes $s @"
Einstieg: Die Digitalisierung beginnt nicht mit Anwendungen, sondern mit verlässlichen Datenprodukten. Das Register ist das fachlich führende Datenprodukt: sicher, konsistent und langfristig verwaltet. Langfristig heißt: Das Modell wird sich ändern müssen.
Konsistente Wahrheit: Register verwalten die fachliche Wahrheit, Anwendungen nur Benutzerinteraktion und Prozessunterstützung. Dasselbe gilt für kleine und mittlere Unternehmen mit Excel-Tabellen, isolierten Einzellösungen und Wissen einzelner Mitarbeitender.
Klare Verantwortung: Andere Register und digitale Dienste erhalten die Daten kontrolliert über standardisierte Schnittstellen. Die Datenhoheit bleibt beim führenden Register.
Abgegrenzte Datenprodukte: Darauf aufbauende Anwendungen lassen sich unabhängig voneinander weiterentwickeln. Ziel sind modulare, interoperable und langfristig wartbare Systeme.
Brücke zur Lösung: Das Register Gateway Server übersetzt zwischen der Sprache der Verträge und der Domänensprache im Backend. So bleibt ein Refactoring im Backend für externe Partner unsichtbar, solange das Gateway den Vertrag weiter erfüllt.
Ehrlich bleiben: Das sind generische Risiken aus der Vision, keine Befunde aus einem bestimmten System.
"@

# ========== Challenge 3 ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Challenge 3: External APIs with use-case semantics'
Add-Chip $s 0.52 1.20 'DRIVERS'
$null = Add-CardGrid $s @(
    @{ t = 'Exchange needs contracts'; d = 'Data exchange between organizations needs explicit contracts. Each contract names the use case it serves, what the data means, who is responsible for it, and who may access it. It is versioned and verifiable, so both sides can evolve without relying on unwritten conventions.' },
    @{ t = 'Avoid catch-all mutations'; d = 'A contract should not offer one broad operation for everything. Consumers stretch it across several use cases, its rules become optional and unclear, and any change risks breaking one of them.' },
    @{ t = 'Avoid bent semantics'; d = 'A contract should not be used for something it only somehow fits. When a consumer needs use case A and is offered operation B, A is forced into B: data changes its meaning, and the owning register no longer knows what it is used for.' }
) 2.05 5.90
$null = Add-QuoteCaption $s 0.52 6.08 12.3 0.65 'Digital services combine data from several registers without taking away their data sovereignty.'
Set-Notes $s @"
Einstieg: Ein Register ist erst dann ein Datenprodukt, wenn es seine Informationen anderen über standardisierte Schnittstellen bereitstellt — sicher, standardisiert und interoperabel zwischen Organisationen.
Verträge: Für Daten anderer Register nutzen digitale Services die standardisierten Schnittstellen über X-Road. So werden Informationen zusammengeführt, ohne die fachliche Verantwortung der einzelnen Register aufzuheben.
Catch-all-Mutationen: Jeder Zugriff wird nach dem Zero-Trust-Prinzip autorisiert und protokolliert. Eine Sammeloperation macht kaum nachvollziehbar, wer was zu welchem Zweck getan hat.
Bent semantics (Semantik umbiegen): Die fachliche Verantwortung für die Daten schließt ihre Bedeutung ein. Fehlt ein passender Use Case, braucht es einen neuen Vertrag.
Brücke zur Lösung (Ziel 3, Use-case ISP): benannte Use Cases als Verträge am Register Gateway Server.
Ehrlich bleiben: X-Road ist im Prototyp nicht angebunden.
"@

# ========== Journey reprise before Goals ==========
$s = Add-TodaysJourneySlide $pres "Reprise vor den Petclinic-Zielen — dieselben drei Stationen wie die Einstiegsagenda." 2

# ========== Goals (Meet Petclinic list) ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Goals for Petclinic'
Add-NumberedGoalList $s @(
    @{ label = 'Scalability by design'; body = 'Scale Gateways and DbQueue out; keep Backend and database few, fat, and highly available' },
    @{ label = 'Use-case ISP'; body = 'Contracts outward; intentional operations inward' },
    @{ label = 'Modern delivery'; body = 'Spec-driven, domain-driven, test-driven — AI as colleague' },
    @{ label = 'Debuggable & observable'; body = 'Logging, traces, health — make production diagnosable' },
    @{ label = 'Security by design'; body = 'Least privilege, assume breach, privacy by default — edge identity, JWT inward, mTLS transport' }
)
Set-Notes $s "Petclinic ist der Prototyp — kein Legacy-Ablösepfad. G1 Scalability by design / Dual Scaling: Backend ≥3 fette Instanzen + fette DB vertikal; Gateways und DbQueue horizontal/auto-scale. G5 Security-by-design-Chips sitzen auf Closed resource server / Edge identity and zero trust."

# ========== Goal slides in Goals-for-Petclinic order (G1 → G5) ==========

# --- G1 Scalability by design ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Dual scaling model'
Add-Chip $s 0.52 1.20 'Scalability by design'
$gwBody = @(
    'Scale out at partner peaks. OpenAPI is contract-first: the spec generates the Gateway server so each instance stays thin and replaceable. Use gateway routing to steer traffic by use case, and gateway aggregation to compose multiple backend calls behind one partner operation. DbQueue is the outbound anti-corruption adapter (e.g. RabbitMQ to peer systems) and also scales horizontally so outbound peaks do not fatten the Backend.',
    '',
    'Gateway routing',
    'Gateway aggregation'
) -join "`r"
$rsBody = 'Run ≥3 identical Backend pods for high availability and rolling updates. Capacity stays vertical: fat Spring Boot instances on a memory-rich PostgreSQL (large heap, warm Hibernate caches, efficient DB pools, no sharding). Partner burst load is absorbed by Gateways, so the Backend stays few and fat.'
$dualCards = Add-CardGrid $s @(
    @{ t = 'Gateways & DbQueue (horizontal)'; d = $gwBody },
    @{ t = 'Backend (vertical with high availability)'; d = $rsBody },
    @{ t = 'Partners & channels'; d = 'Partners and channels talk only to Gateways — never to the resource server API.' }
)
try {
    $null = Set-HyperlinkByLabel $dualCards[0].Body.TextFrame.TextRange 'Gateway routing' 'https://learn.microsoft.com/en-us/azure/architecture/patterns/gateway-routing'
    $null = Set-HyperlinkByLabel $dualCards[0].Body.TextFrame.TextRange 'Gateway aggregation' 'https://learn.microsoft.com/en-us/azure/architecture/patterns/gateway-aggregation'
} catch {
    Write-Warning 'Could not attach Dual scaling hyperlinks'
}
Set-Notes $s @"
ADR 0003 proposed / ADR 0006 proposed. Prototyp-Lücke: app/gateway ist nur .gitkeep-Scaffold.
mTLS / X-Road gehören zu Edge identity and zero trust → Transport trust.
Rate limiting / Quoten am Gateway formen, wie viel Peak den Resource Server erreicht — im Prototyp noch nicht verdrahtet.
"@

# --- Petclinic components ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Petclinic components'
$componentsSvg = Join-Path $ImagesRoot 'components.svg'
$null = Add-CenteredPicture $s $componentsSvg 0.5 0.95 12.333 5.4

# --- Scalability by design (Challenge 1 replies) ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Scalability by design'
Add-Chip $s 0.52 1.20 'Scalability by design'
$null = Add-CardGrid $s @(
    @{ t = 'Reporting & DB I/O'; d = 'A cleaner domain means simpler queries — less OLTP/reporting tangle on the same fragile paths. Residual heavies use intentional QueryDSL (plan-tuned queries), not catch-all ORM graphs.' },
    @{ t = 'Short transactions'; d = 'Keep DB work short. Long work stays outside the lock window. Speaking bar: anything over about one second in a transaction is treated as a bug.' },
    @{ t = 'Why the ceiling moves'; d = 'Gateways take partner peaks; ≥3 resource-server pods are an HA floor, not infinite vertical scale. A refactorable model enables sharper queries and later caching — and avoids the "cannot change the model" trap.' }
)
Set-Notes $s @"
Kein Warehouse-/Read-Replica-Claim, solange nicht entschieden — Engpass über Query-Form, Modellklarheit und QueryDSL-Escape-Hatch.
Hausregel: >~1s in einer Transaktion gilt als Bug; lange Partner-Orchestrierung bleibt außerhalb des DB-Lock-Fensters. Prototyp erzwingt noch kein kodiertes Timeout.
Indizes / Lasttests: Residual-Tuning nach sauberem Modell (Performance-Folie). Warm Hibernate caches bleiben Kapazitätsformulierung beim Dual Scaling.
Rate limiting ergänzt kurze Transaktionen — Primärclaim Partner blast radius bleibt auf Use-case ISP.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Closed resource server + Gateways'
Add-Chip $s 0.52 1.20 'Scalability by design'
Add-Chip $s 3.90 1.20 'Security by design'
$layout3 = Get-ThreeColumnLayout
$null = Add-TrustBoundaryCard $s $layout3.Lefts[0] $layout3.Top $layout3.CardW $layout3.CardH
$adapterBody = @(
    'Each Gateway is an Adapter and anti-corruption layer: it owns the partner-facing contract and maps partner models into the resource server''s domain language using the API triad. DbQueue is the outbound Adapter: it maps domain outbound traffic and keeps weaker external messaging dialects at DbQueue, parallel to inbound Gateways. Weaker edge protocols (e.g. SOAP with Basic Auth) stay on that gateway only; the resource server keeps one strong inward stack — mTLS plus JWT.',
    '',
    'Anti-corruption layer'
) -join "`r"
$adapterCard = Add-Card $s $layout3.Lefts[1] $layout3.Top $layout3.CardW $layout3.CardH 'Gateway & DbQueue as Adapter' $adapterBody
Add-Appear $s $adapterCard.Card | Out-Null
Add-Appear $s $adapterCard.Title $true | Out-Null
Add-Appear $s $adapterCard.Body $true | Out-Null
try {
    $tr = $adapterCard.Body.TextFrame.TextRange
    $null = Set-HyperlinkByLabel $tr 'Anti-corruption layer' 'https://learn.microsoft.com/en-us/azure/architecture/patterns/anti-corruption-layer'
} catch {
    Write-Warning 'Could not attach Adapter hyperlinks'
}
$patchCard = Add-Card $s $layout3.Lefts[2] $layout3.Top $layout3.CardW $layout3.CardH 'Adapter patchable without backend redeploy' 'Each adapter is lightweight and easy to update. The backend redeploys only when the internal model changes. Database schema and entities change only in compatible ways; incompatible changes are planned separately. In minor releases, removed properties are only marked deprecated. They are deleted only in a major release.'
Add-Appear $s $patchCard.Card | Out-Null
Add-Appear $s $patchCard.Title $true | Out-Null
Add-Appear $s $patchCard.Body $true | Out-Null
Set-Notes $s @"
Prototyp: app/gateway ist nur .gitkeep. Kein Rate-Limiter im Prototyp.
Partner-spezifische Quoten gehören an die Gateway-Trust-Boundary — nicht in den geschlossenen Resource Server.
Inward mTLS+JWT-Detail: Edge identity and zero trust. MS Learn: anti-corruption-layer.
"@

# --- Edge identity and zero trust ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Edge identity and zero trust'
Add-Chip $s 0.52 1.20 'Scalability by design'
Add-Chip $s 3.90 1.20 'Security by design'
$transportBody = @(
    'Only Petclinic-controlled gateways reach the resource server. Accepts only Gateway traffic over mTLS (HTTP over mutually authenticated TLS). Applied Zero trust, often summarized as "never trust, always verify.". Trust only parties that can prove themselves with gateway certificates.',
    '',
    'Zero trust principles',
    'X-Road Documentation'
) -join "`r"
$securityCards = Add-CardGrid $s @(
    @{ t = 'Edge identity'; d = 'Gateways own partner-facing identity — OAuth, OIDC, WebAuthn, SSO, and partner mTLS. DbQueue owns outbound edge identity and credentials toward external systems. Outward security dialects stop at the edge; they never leak into the resource server.' },
    @{ t = 'Resource server JWT'; d = 'The backend is a Spring Security resource server. It accepts a normalized JWT carrying tenant and roles, and authorizes against that token — not against every partner IdP protocol.' },
    @{ t = 'Transport trust'; d = $transportBody }
)
try {
    $null = Set-HyperlinkByLabel $securityCards[2].Body.TextFrame.TextRange 'Zero trust principles' 'https://learn.microsoft.com/en-us/security/zero-trust/zero-trust-overview' -Last
    $null = Set-HyperlinkByLabel $securityCards[2].Body.TextFrame.TextRange 'X-Road Documentation' 'https://docs.x-road.global/' -Last
} catch {
    Write-Warning 'Could not attach Edge identity and zero trust Transport trust hyperlinks'
}
Set-Notes $s @"
Look-ahead. ADR 0003 proposed; kundennahe Autorisierung und JWT-Propagation brauchen noch ein Follow-up-ADR.
Prototyp-Lücke: APIs heute anonym (SecurityConfiguration ohne Auth); app/gateway Stub; noch keine JWT-Resource-Server-Verdrahtung. Folienfläche = Zieldesign.
Partner blast radius / Quoten: Use-case ISP.
https://learn.microsoft.com/en-us/security/zero-trust/zero-trust-overview · https://docs.x-road.global/
"@

# --- G3 Use-case ISP ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Use-case ISP — answer to partner APIs'
Add-Chip $s 0.52 1.20 'Use-case ISP'
$null = Add-CardGrid $s @(
    @{ t = 'Outward: Gateway contracts'; d = 'Named use cases in OpenAPI. No UpdateXAttributes string-key bag as product API. Validate at the edge; map into the domain.' },
    @{ t = 'Inward: intentional surfaces'; d = 'REST for single-table. GraphQL for multi-aggregate use cases. QueryDSL for optimized reads. Gateways choose the call.' },
    @{ t = 'Partner blast radius'; d = 'Isolate noisy partners at the edge: gateway deployables can be split per partner or integration when needed. Rate limiting, back-pressure, and partner-specific caching stop one partner from starving the others — without pushing that complexity into the resource server.' }
)
Set-Notes $s @"
Kontrast zu Catch-all-Mutationen und Attribute-Bags ohne Use-Case-Semantik.
ADR 0003 proposed — Gateway-Kardinalität (pro Partner / Integration) noch offen. Edge-Controls (Rate limiting, Back-pressure, Caching) im Prototyp nicht verdrahtet; app/gateway nur Scaffold.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Domain clarity — answer to model debt'
Add-Chip $s 0.52 1.20 'Use-case ISP'
$null = Add-CardGrid $s @(
    @{ t = 'Ownership-bound concepts'; d = 'Explicit entities and embeddings over a global attribute soup. JsonJpa entity = persistence + JSON + default REST.' },
    @{ t = 'Validate at the edge of persist'; d = 'verify() applies Bean Validation (and optional custom checks) before save, so invalid state fails in the domain, not in controllers or the DB.' },
    @{ t = 'Separate identity from business equality'; d = 'equals/hashCode use id + version for JPA; isEqual compares semantic fields for tests and domain logic.' },
    @{ t = 'Mutate intentionally'; d = 'Few chainable setters for optional/relation updates; merge / withId for copy and persistence without ad-hoc field plumbing.' },
    @{ t = 'One type for JPA and API'; d = 'The entity is the JPA map and the JSON contract (writeJson / builder / extraJson), so you avoid a parallel DTO layer for the core model.' },
    @{ t = 'Uniform, lean subclasses'; d = 'Lifecycle helpers (isNew, isPersisted) and cross-cutting behavior stay in the base; entity classes mainly declare fields, constraints, and the required operations.' }
)
Set-Notes $s @"
Sale/Permission-Split nicht als erledigt darstellen. Pricing-Engine auf diesen Folien nicht ausgearbeitet — Hebel bleibt Entflechtung Sale vs Permission (Zielprinzip, nicht kodiert).
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Petclinic entity model'
$entitiesPng = Join-Path $ImagesRoot 'entities.png'
$null = Add-CenteredPicture $s $entitiesPng 0.5 0.95 12.333 5.4

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Internal API triad — same domain model'
Add-Chip $s 0.52 1.20 'Use-case ISP'
Add-Chip $s 3.50 1.20 'Scalability by design'
$restBody = @(
    'Spring Data REST on Spring Data JPA — single-table CRUD, paging, filtering, and ETag concurrency, with thin Before/After hooks. QueryDSL Q-types bind GET query parameters to type-safe predicates and typed property paths for SQL-backed searches. Relations stay out of the default payload, so lazy loading is not accidentally broken; load related aggregates via follow-up calls or GraphQL.',
    '',
    'Spring Data JPA',
    'Spring Data REST'
) -join "`r"
$gqlBody = @(
    'Schema-first — cross-table queries and mutations as one intentional use case in one transaction, against the same JPA domain model. Controllers use repositories and QueryDSL predicates for dynamic filters. Intentional queries replace chatty multi-call REST graphs and keep N+1 under control.',
    '',
    'GraphQL',
    'Spring GraphQL'
) -join "`r"
$querydslBody = @(
    'Type-safe QueryDSL for plan-sensitive queries with multiple joins, aggregation, grouping and other sophisticated database operations, against the same JPA domain model — a typed alternative to hand-written query strings. Controllers delegate to services within Spring transactions.',
    '',
    'QueryDSL'
) -join "`r"
$triadCards = Add-CardGrid $s @(
    @{ t = 'REST'; d = $restBody },
    @{ t = 'GraphQL'; d = $gqlBody },
    @{ t = 'QueryDSL'; d = $querydslBody }
)
try {
    # Link the explicit footer references (last occurrence), not the in-prose mentions
    $null = Set-HyperlinkByLabel $triadCards[0].Body.TextFrame.TextRange 'Spring Data JPA' 'https://spring.io/projects/spring-data-jpa' -Last
    $null = Set-HyperlinkByLabel $triadCards[0].Body.TextFrame.TextRange 'Spring Data REST' 'https://spring.io/projects/spring-data-rest' -Last
    # Footer "GraphQL" must not match the substring inside "Spring GraphQL" — link via CR-delimited footer
    $gqlTr = $triadCards[1].Body.TextFrame.TextRange
    $gqlText = $gqlTr.Text
    $gqlFooter = $gqlText.IndexOf("`rGraphQL`r")
    if ($gqlFooter -ge 0) {
        Set-HyperlinkRange $gqlTr ($gqlFooter + 2) 'GraphQL'.Length 'https://graphql-java.com/'
    }
    $null = Set-HyperlinkByLabel $gqlTr 'Spring GraphQL' 'https://spring.io/projects/spring-graphql' -Last
    $null = Set-HyperlinkByLabel $triadCards[2].Body.TextFrame.TextRange 'QueryDSL' 'https://github.com/OpenFeign/querydsl' -Last
} catch {
    Write-Warning 'Could not attach Internal API triad hyperlinks'
}
Set-Notes $s @"
ADR 0002 / 0004 accepted.
Lange Partner-Orchestrierung gehört in den Gateway, nicht in eine lange DB-Transaktion.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Explore the CRUD operations'
$halPng = Join-Path $ImagesRoot 'explorer.png'
$null = Add-CenteredPicture $s $halPng 0.5 0.95 12.333 5.4
Set-Notes $s ''

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Explore GraphQL queries and mutations'
$graphiqlPng = Join-Path $ImagesRoot 'graphiql.png'
$null = Add-CenteredPicture $s $graphiqlPng 0.5 0.95 12.333 5.4
Set-Notes $s ''

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Craft a complex query with QueryDSL'
$sqlSelect = @'
SELECT
  l.external_id AS point_of_sale,
  CASE WHEN i.id IS NULL THEN 1 ELSE 0 END
    AS invoice_status,
  COUNT(DISTINCT s.id) AS total_number,
  COALESCE(SUM(p.amount), 0) AS total_amount
FROM sale s
JOIN location l ON l.id = s.point_of_sale_id
LEFT JOIN product p ON p.sale_id = s.id
LEFT JOIN invoice i ON i.sale_id = s.id
-- optional filters
WHERE l.external_id = :pointOfSale
  AND i.id IS NULL
GROUP BY point_of_sale, invoice_status
ORDER BY point_of_sale, invoice_status
'@
$querydslImpl = @'
var query = new JPAQueryFactory(entityManager)
  .select(location.externalId, invoiceStatus,
    totalNumber, totalAmount)
  .from(sale).join(sale.pointOfSale, location)
  .leftJoin(sale.allProduct, product)
  .leftJoin(invoice).on(invoice.sale.eq(sale))
  .groupBy(location.externalId, invoiceStatus)
  .orderBy(location.externalId.asc(),
    invoiceStatus.asc());
if (pointOfSaleExternalId != null) {
  query.where(location.externalId
    .eq(pointOfSaleExternalId));
}
if (requestedInvoiceStatus != null) {
  query.where(requestedInvoiceStatus == 1
    ? invoice.id.isNull()
    : invoice.id.isNotNull());
}
'@


Add-TwoColumnCode $s 'SQL' $sqlSelect 'QueryDSL' $querydslImpl
$querydslQuote = '"Craft a query tuned to the database execution plan — joins, aggregation, CASE — then implement it with type-safe QueryDSL. Services run it in a read-only Spring transaction under /api."'
$null = Add-QuoteCaption $s 0.52 6.08 12.3 0.65 $querydslQuote
Set-Notes $s "Evidence: SaleQueryController / QuerySaleByPointOfSaleBuilder; Quelle json-jpa-query-controller.adoc."

# --- G4 Modern delivery ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Monorepo building blocks'
Add-Chip $s 0.52 1.20 'Modern delivery'
$null = Add-CardGrid $s @(
    @{ t = 'app/backend'; d = 'Resource server of the system. Delivered as a container image for deployment in a Kubernetes cluster.' },
    @{ t = 'app/gateway'; d = 'Gateway service for the prototype. The final design allows different technologies: SOAP for existing WSDL contracts, REST with OpenAPI (preferred), and RabbitMQ to synchronize other systems.' },
    @{ t = 'app/migrate'; d = 'One-shot job that applies schema changes once, on purpose. A failed migration fails the deploy step cleanly. It uses a privileged DB user; the backend stays least-privilege.' },
    @{ t = 'lib/backend-api'; d = 'Thin shared library with domain entities and API types. Modules reuse the domain model without pulling complex dependencies, keeping the app classpath small.' },
    @{ t = 'lib/backend-data'; d = 'The heavy runtime: Spring Boot starters for JPA, REST, GraphQL, QueryDSL, Security, and Liquibase, plus repositories, controllers, and services. Builds on backend-api.' },
    @{ t = 'lib/gateway-retail'; d = 'One example for the contract implementation in the gateway: implements the retail API from openapi/retail.yaml. Server interfaces are generated from the contract; builds on lib/gateway-base.' }
)
Set-Notes $s @"
Folie beschreibt den Ziel-Modulschnitt (arc42 Kapitel 5).
Prototyp-Lücken: kein Dockerfile/Kubernetes-Manifeste — BackendRunner lokal; app/gateway und app/migrate nur Scaffold; Liquibase läuft heute noch im Backend mit App-DB-User.
Evidence: Root-POM, BackendRunner, arc42 Kapitel 5.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Repository structure'
$repoTree = @(
    '.',
    '├── .agents/skills/     Agent skills',
    '├── app/                Runnable apps',
    '├── doc/                Implementation guides',
    '├── lib/                Shared libraries',
    '├── obsidian/           Knowledge graph',
    '├── openapi/            External API contracts',
    '├── openspec/           Normative specs',
    '├── AGENTS.md           Agent instructions',
    '├── HUMANS.md           Human instructions',
    '└── README.md           Command register'
) -join "`r"
$null = Add-CodeFragment $s $repoTree
Set-Notes $s ''

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Lean code & extension points'
Add-Chip $s 0.52 1.20 'Modern delivery'
$null = Add-CardGrid $s @(
    @{ t = 'Clear extension points'; d = 'Base controllers, Before/After hooks, GraphQL ops, QueryDSL queries. Cross-table logic in services. Entities: verify, merge, of.' },
    @{ t = 'Cross-cutting concerns'; d = 'Stay Spring-native: prefer starter capabilities over custom frameworks. Spring OpenTelemetry integration. Spring Actuator for production-ready health operations. Logging observability-friendly with JSON. Spring Cache integration for future optimizations. Spring Security as a cross-cutting concern (see Edge identity and zero trust).' },
    @{ t = 'Fast startup at the edge'; d = 'Gateways stay thin and OpenAPI-generated so they start and patch quickly under partner load. The resource server stays few and fat; classpath split (backend-api vs backend-data) keeps the change surface small.' }
)
Set-Notes $s @"
Evidence: JsonJpaRestControllerBase; SaleRestController fast leer; Actuator health.
Hooks sind optionale Overrides — Base liefert Lifecycle-Logging; anfassen erst bei Use-Case-Bedarf (z. B. Outbox im After-Hook).
Prototyp heute: Actuator health + Security-Starter ohne JWT/Tenant; OpenTelemetry und Cache noch nicht verdrahtet — Folienfläche Look-ahead. app/gateway nur .gitkeep.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Spec-driven delivery — AI as colleague'
Add-Chip $s 0.52 1.20 'Modern delivery'
$null = Add-CardGrid $s @(
    @{ t = 'arc42/'; d = 'Bird''s-eye architecture view — constraints, solution strategy, and decisions' },
    @{ t = 'openapi/'; d = 'Contracts for the external APIs provided by the gateway' },
    @{ t = 'openspec/'; d = 'Normative requirements and scenarios' },
    @{ t = 'doc/*'; d = 'Implementation guides for backend, gateway, and migrate — how to build' },
    @{ t = '.agents/skills'; d = 'Repeatable agent playbooks' },
    @{ t = 'obsidian/'; d = 'Agent-only knowledge graph' }
) 2.05 5.90
$null = Add-QuoteCaption $s 0.52 6.08 12.3 0.65 "When artifacts conflict, resolve discrepancies according to the truth order:`vcode and tests → arc42/ → doc/ → openapi/ → openspec/ → obsidian/."
Set-Notes $s "Menschen editieren obsidian/ nicht — nur Agenten."

# --- G5 Debuggable & observable ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Debuggable & observable'
Add-Chip $s 0.52 1.20 'Debuggable & observable'
$null = Add-CardGrid $s @(
    @{ t = 'Lifecycle logging'; d = 'Lifecycle logging in controller hooks — e.g. Before- and After-callbacks in REST controllers. Set breakpoints on REST operations (distinguishable by HTTP verb) or GraphQL operations. Hibernate can log SQL statements and binding values for persistence-level diagnosis.' },
    @{ t = 'Central exception mapping'; d = 'Shared exception mappers turn failures into consistent status and message mapping for callers and logs. Set breakpoints on expected exception paths to see the mapped status and message land uniformly in the log.' },
    @{ t = 'Extension points'; d = 'Extension points exist for API triad controllers. Complex custom code lives in service classes with clear delegation from the controller — keep controllers thin and breakpoints meaningful.' }
)
Set-Notes $s @"
Klassen: JsonJpaRestControllerBase; EndpointRestControllerAdvice, GraphqlExceptionResolverAdapter, EndpointExceptionResolver.
OpenTelemetry bleibt nächster Schritt (Spring Starter; Traces Gateway → Resource Server) — im Prototyp noch nicht verdrahtet.
"@

# --- Journey reprise before closing evidence ---
$s = Add-TodaysJourneySlide $pres "Reprise vor der Praxis-Sektion — dieselben drei Stationen wie die Einstiegsagenda." 3

# --- Closing evidence (no goal assignment) ---
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Working now'
$null = Add-TitleOnlyCardGrid $s @(
    @{ t = 'Multi-module Maven layout (app/backend, lib/backend-api, lib/backend-data)'; mrs = @(1) },
    @{ t = 'Sale-centric domain with entities and embeddings and generic operations (verify, isEqual, merge, intentional setters) with normative OpenSpec'; mrs = @(6, 7, 8, 9, 10) },
    @{ t = 'REST with full CRUD on domain entities'; mrs = @(1) },
    @{ t = 'GraphQL queries and mutations on domain entities with normative OpenSpec'; mrs = @(2, 3, 4, 5, 14) },
    @{ t = 'QueryDSL query path on Sale with normative OpenSpec'; mrs = @(12, 13) },
    @{ t = 'Skills with mature implementation guides for the JPA entity model with normative OpenSpec'; mrs = @(9, 10, 11) }
)
Set-Notes $s @"
Status-Folie — nur accepted ADRs und implementierter Code.
PR-!N-Footer nur Sprecherhilfe.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Comming soon'
$null = Add-TitleOnlyCardGrid $s @(
    'Implementation for app/gateway and app/migrate',
    'Automated dependency updates with Renovate',
    'Consistent code formatting with Spotless',
    'OpenTelemetry not wired yet',
    'Permission entity and cancel propagation (bubble down)',
    'Domain slicing strategy, e.g. gateways by technology, gateways by partner system, gateways by contract, one single backend for the domain, backend by domain slice',
    'Skills and implementation guides for JPA datatypes beyond String/int and for ManyToMany',
    'Arc42 documentation (bird''s eye view) as a draft, updated continuously',
    'Agile development process applied in our team — learning to use it, fine-tuning the AI support',
    'Tenant separation: Hibernate''s @TenantId with tenant from JWT scopes queries and mutations (privacy by default)',
    'Local Kubernetes with Rancher Desktop and k3s',
    'Continuous integration: lint, compile, test with Testcontainers, build container images, Renovate'
)
Set-Notes $s @"
Status-Folie — nur accepted ADRs und implementierter Code.
Nicht sagen „kein Migrationskonzept“: ADR 0001 accepted deckt versionierte DB-Migrationen ab. Gateway/migrate heute Scaffold.
"@

$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Performance — leave maximum room to tune'
$null = Add-CardGrid $s @(
    @{ t = 'Clean model first'; d = 'Leave maximum room to tune: prioritize a clean domain and workable API surfaces before locking in performance shortcuts.' },
    @{ t = 'Still available in the real system'; d = 'In production we can still add optimizations at critical paths — for example database indexes, or QueryDSL for execution-plan-optimized queries in the backend REST API (e.g. statistics) — without redesigning the whole stack.' },
    @{ t = 'Prove it under load'; d = 'Load tests will verify those measures. They pay off most when the data model is already clean.' }
)
Set-Notes $s @"
Prototyp: Performance-Optimierungen bewusst zurückgestellt — noch keine vorzeitigen Indizes/Plan-Tuning.
Vorschlag: Baseline-Lasttest ohne Extra-Indizes, dann Delta nach Indexen; optional mTLS an/aus unter gleicher Last. Kein Claim auf produktionsidentische Hardware — wiederholbare Baseline und Deltas.
"@

# Save (overwrite in place; if locked, write a sibling .new.pptx)
$slideCount = $pres.Slides.Count
$savePath = $OutputPath
try {
    Write-Host "Saving to $savePath"
    $pres.SaveAs($savePath, $ppSaveAsOpenXMLPresentation)
} catch {
    $savePath = Join-Path $PSScriptRoot 'first-look-architecture.new.pptx'
    Write-Warning "Primary file locked; saving to $savePath instead. Close the open PPTX and re-run, or rename .new.pptx."
    $pres.SaveAs($savePath, $ppSaveAsOpenXMLPresentation)
}
$pres.Close()
$ppt.Quit()
[System.Runtime.InteropServices.Marshal]::ReleaseComObject($pres) | Out-Null
[System.Runtime.InteropServices.Marshal]::ReleaseComObject($ppt) | Out-Null
[GC]::Collect()
[GC]::WaitForPendingFinalizers()
Write-Host ("Done. Slides={0} SizeKB={1:N0} Path={2}" -f $slideCount, ((Get-Item $savePath).Length / 1KB), $savePath)
