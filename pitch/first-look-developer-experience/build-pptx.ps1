#Requires -Version 5.1
$ErrorActionPreference = 'Stop'

$TemplatePath = Join-Path (Split-Path $PSScriptRoot -Parent) 'slide-master.potx'
$OutputPath   = Join-Path $PSScriptRoot 'first-look-developer-experience.pptx'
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
$msoShapeChevron = 52
$msoTrue = -1
$msoFalse = 0
$msoAnchorTop = 1
$msoAnchorMiddle = 3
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
    if ($want -eq 'Title and two content') { $want = 'Two Content' }
    if ($want -eq 'Three content grey') { $want = 'Blank' }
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
        return
    }
    $size = if ($text.Length -gt 42) { 24 } elseif ($text.Length -gt 32) { 26 } else { 28 }
    $titleBox = Add-TextBox $slide 0.52 0.20 12.28 0.70 $text $size $true $Dark $ppAlignCenter
    $titleBox.TextFrame.VerticalAnchor = $msoAnchorMiddle
}

function Set-Notes($slide, [string]$text) {
    if ([string]::IsNullOrWhiteSpace($text)) { return }
    try {
        $slide.NotesPage.Shapes.Placeholders.Item(2).TextFrame.TextRange.Text = $text
    } catch {
        Write-Warning "Could not set notes on slide $($slide.SlideIndex)"
    }
}

function Set-ContentPlaceholderTitleBody($placeholder, [string]$title, [string]$body, [double]$bodySize = $SizeColumnBody, [string]$outcome = '') {
    $left = $placeholder.Left / 72.0
    $top = $placeholder.Top / 72.0
    $width = $placeholder.Width / 72.0
    $height = $placeholder.Height / 72.0
    $titleH = 0.62
    $gap = 0.02
    $pad = 0.22

    $panel = Add-Box $placeholder.Parent $left $top $width $height $Light
    $msoSendToBack = 1
    $msoBringToFront = 0
    $panel.ZOrder($msoSendToBack) | Out-Null

    $titleBox = Add-TextBox $placeholder.Parent ($left + $pad) ($top + $pad) ($width - 2 * $pad) $titleH $title $SizeColumnTitle $true $Dark $ppAlignLeft
    $titleBox.TextFrame.VerticalAnchor = $msoAnchorTop
    $titleBox.TextFrame.WordWrap = $msoTrue

    $placeholder.Top = In ($top + $pad + $titleH + $gap)
    $placeholder.Left = In ($left + $pad)
    $placeholder.Width = In ($width - 2 * $pad)
    $placeholder.Height = In ([Math]::Max(0.8, $height - (2 * $pad) - $titleH - $gap))
    $placeholder.TextFrame.MarginLeft = 0
    $placeholder.TextFrame.MarginRight = 0
    $placeholder.TextFrame.MarginTop = 0
    $placeholder.TextFrame.MarginBottom = 0
    $placeholder.TextFrame.VerticalAnchor = $msoAnchorTop
    $placeholder.TextFrame.WordWrap = $msoTrue
    $placeholder.TextFrame2.AutoSize = 0

    $fullBody = if ([string]::IsNullOrWhiteSpace($outcome)) { $body } else { "$body`r$outcome" }
    $tr = $placeholder.TextFrame.TextRange
    $tr.Text = $fullBody
    $tr.Font.Name = 'Tahoma'
    $ppBulletNone = 0
    for ($p = 1; $p -le $tr.Paragraphs().Count; $p++) {
        $pn = $tr.Paragraphs($p)
        try { $pn.ParagraphFormat.Bullet.Type = $ppBulletNone } catch {}
        try { $pn.ParagraphFormat.Bullet.Visible = $msoFalse } catch {}
        $pn.Font.Name = 'Tahoma'
        $pn.Font.Bold = $msoFalse
        $pn.Font.Size = [double]$bodySize
        $pn.Font.Color.RGB = (RGB $Mid)
        try { $pn.ParagraphFormat.SpaceBefore = 0 } catch {}
        try { $pn.ParagraphFormat.SpaceAfter = 2 } catch {}
        try { $pn.ParagraphFormat.SpaceWithin = 1.0 } catch {}
    }
    $placeholder.ZOrder($msoBringToFront) | Out-Null
    $titleBox.ZOrder($msoBringToFront) | Out-Null
    return @{ Panel = $panel; Title = $titleBox; Body = $placeholder }
}

function Get-ContentPlaceholders($slide) {
    $list = @()
    $placeholders = $slide.Shapes.Placeholders
    for ($i = 1; $i -le $placeholders.Count; $i++) {
        $ph = $placeholders.Item($i)
        if ($null -ne $slide.Shapes.Title -and $ph.Id -eq $slide.Shapes.Title.Id) { continue }
        $list += $ph
    }
    return $list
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
    $tr.Font.Size = [double]$size
    $tr.Font.Bold = $(if ($bold) { $msoTrue } else { $msoFalse })
    $tr.Font.Color.RGB = (RGB $colorHex)
    $tr.ParagraphFormat.Alignment = $align
    $sh.Left = $l; $sh.Top = $t; $sh.Width = $w; $sh.Height = $h
    return $sh
}

function Add-Appear($slide, $shape, [bool]$withPrevious = $false) {
    # No animations — speaker advances slides only; keep call sites as documentation of visual groups.
    return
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

function Add-Card($slide, $left, $top, $width, $height, [string]$title, [string]$body) {
    $card = Add-Box $slide $left $top $width $height $Light
    $pad = 0.22
    $titleH = 0.62
    $gap = 0.02
    $titleTop = $top + $pad
    $t = Add-TextBox $slide ($left + $pad) $titleTop ($width - 2 * $pad) $titleH $title $SizeColumnTitle $true $Dark $ppAlignLeft
    $t.TextFrame.VerticalAnchor = $msoAnchorTop
    $t.TextFrame.WordWrap = $msoTrue

    $bodyTop = $titleTop + $titleH + $gap
    $bodyH = [Math]::Max(0.5, ($top + $height) - $bodyTop - $pad)
    $b = Add-TextBox $slide ($left + $pad) $bodyTop ($width - 2 * $pad) $bodyH $body $SizeColumnBody $false $Mid $ppAlignLeft
    $b.TextFrame.VerticalAnchor = $msoAnchorTop

    return @{ Card = $card; Title = $t; Body = $b }
}

function Add-CardGrid($slide, [array]$items) {
    $list = @($items)
    $slots = if ($list.Count -le 3) { 3 } else { 6 }
    while ($list.Count -lt $slots) { $list += @{ t = ''; d = '' } }

    $cols = 3
    $rows = [int]($slots / 3)
    $marginL = 0.52
    $gapX = 0.22
    $gapY = 0.20
    $cardW = (13.333 - (2 * $marginL) - (($cols - 1) * $gapX)) / $cols
    $top0 = 2.05
    $bottom = 6.60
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
        if ([string]::IsNullOrWhiteSpace($title) -and [string]::IsNullOrWhiteSpace($body)) { continue }
        $card = Add-Card $slide $left $top $cardW $cardH $title $body
        Add-Appear $slide $card.Card | Out-Null
        Add-Appear $slide $card.Title $true | Out-Null
        Add-Appear $slide $card.Body $true | Out-Null
        $all += $card
    }
    return $all
}

function Add-CenteredUseCaseQuote($slide, [string]$text, [double]$top = 1.85, [double]$left = 1.10, [double]$width = 11.10, [double]$fontSize = $SizeQuote) {
    $maxHeight = 4.50
    $barW = 0.10
    $gap = 0.32
    $padX = 0.06
    $padY = 0

    # Text first (top-aligned) so we can size the yellow bar to the rendered text height
    $tb = Add-TextBox $slide ($left + $barW + $gap + $padX) ($top + $padY) ($width - $barW - $gap - $padX) $maxHeight $text $fontSize $false $Mid $ppAlignLeft
    $tb.TextFrame.VerticalAnchor = $msoAnchorTop
    $tb.TextFrame.WordWrap = $msoTrue
    $tb.TextFrame.MarginTop = 0
    $tb.TextFrame.MarginBottom = 0
    $tr = $tb.TextFrame.TextRange
    $tr.Font.Name = 'Tahoma'
    $tr.Font.Italic = $msoTrue
    $tr.ParagraphFormat.SpaceAfter = 0

    $textH = [Math]::Max(0.5, ($tr.BoundHeight / 72.0))
    $tb.Height = (In $textH)

    $quoteH = $textH + (2 * $padY)
    $bar = $slide.Shapes.AddShape($msoShapeRectangle, (In $left), (In $top), (In $barW), (In $quoteH))
    $bar.Fill.Solid()
    $bar.Fill.ForeColor.RGB = (RGB $Yellow)
    $bar.Line.Visible = $msoFalse
    $bar.Shadow.Visible = $msoFalse

    Add-Appear $slide $bar | Out-Null
    Add-Appear $slide $tb $true | Out-Null
    return @{ Bar = $bar; Text = $tb; Left = $left; Top = $top; Height = $quoteH; Bottom = ($top + $quoteH) }
}

function Add-RoleLeadQuote($slide, [string]$text) {
    # Same yellow-gutter quote style; font size matches bold column/card titles (18)
    return Add-CenteredUseCaseQuote $slide $text 1.05 0.52 12.28 $SizeQuote
}

# Editable Consolas fragment under the title. No chrome; centered in the content area.
# Optional $minWidth (inches) keeps paired code blocks the same width while staying centered.
function Add-CodeFragment($slide, [string]$code, [int]$fontSize = $SizeCode, [double]$minWidth = 0) {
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
    if ($minWidth -gt 0) { $textW = [Math]::Max($textW, $minWidth) }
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
    return @{ Code = $tb; Width = $w }
}

function Push-ContentPlaceholdersBelow($slide, [double]$minTopInches) {
    $minTop = In $minTopInches
    $allPlaceholders = @(Get-ContentPlaceholders $slide)
    if ($allPlaceholders.Count -eq 0) { return }

    $commonHeight = [double]::MaxValue
    foreach ($ph in $allPlaceholders) {
        $height = [Math]::Max((In 1.0), $ph.Height - [Math]::Max(0, $minTop - $ph.Top))
        if ($height -lt $commonHeight) { $commonHeight = $height }
    }

    foreach ($ph in $allPlaceholders) {
        $ph.Top = $minTop
        $ph.Height = $commonHeight
    }
}

function Add-JourneyTimeline($slide, [array]$stops, [int]$highlightStep = 0) {
    $n = $stops.Count
    if ($n -eq 0) { return }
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
            $sh.Fill.ForeColor.RGB = (RGB $Mid)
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

        $cap = Add-TextBox $slide ($x + 0.10) 3.85 ($chipW - 0.20) 2.40 "$($stop.title)`r$($stop.sub)" $SizeColumnTitle $true $Dark $ppAlignLeft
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
        @{
            n = 1
            title = 'Extension points for business logic and debugging'
            sub = 'Using domain events for transactional changes, delegating business logic for queries and mutations, hooks before and after each transaction in the REST API - with the option to debug everything with ease.'
        },
        @{
            n = 2
            title = 'Meet agent Smith, a new member of our team.'
            sub = 'Joining us from the digital frontier to handle the heavy lifting, freeing you up for the work that truly matters.'
        },
        @{
            n = 3
            title = 'An outlook to Observability'
            sub = 'Cross-cutting Telemetry with Spring-Boot starter; monitoring performance facts; monitoring business facts.'
        }
    )
}

function Get-JourneyTitleLine {
    # Single source of truth: slide 1 subtext tracks Get-JourneyStops titles
    return ((Get-JourneyStops | ForEach-Object { $_.title.TrimEnd('.') }) -join ' · ')
}

function Add-TodaysJourneySlide($pres, [string]$notes, [int]$highlightStep = 0) {
    $s = Add-SlideFromLayout $pres 'Title only'
    Set-TitleText $s "Today's journey"
    Add-JourneyTimeline $s (Get-JourneyStops) $highlightStep
    Set-Notes $s $notes
    return $s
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
Set-TitleText $s 'Petclinic developer experience'
$null = Add-TextBox $s 1.0 2.6 11.3 0.55 'Technical deep-dive for decision support' 20 $false $Mid $ppAlignCenter
$agendaTitleLine = Get-JourneyTitleLine
$null = Add-TextBox $s 2.0 3.2 9.3 1.4 $agendaTitleLine 16 $false $Dark $ppAlignCenter
Set-Notes $s 'Ziel des Meetings: Petclinic Developer Experience diskutieren und Entscheidungshilfe geben.'

# ========== SLIDE 2: Agenda (stop 1 yellow) ==========
$s = Add-TodaysJourneySlide $pres '' 1

# ========== SLIDE 3: Debugging (right after agenda stop 1) ==========
$s = Add-SlideFromLayout $pres 'Title and two content'
Set-TitleText $s 'Debugging'
$dbgLead = Add-RoleLeadQuote $s 'Debugging is how we show the use case live in this repository.'
Push-ContentPlaceholdersBelow $s ($dbgLead.Bottom + 0.14)
$dbgCols = @(Get-ContentPlaceholders $s)
$dbgLeft = @"
Run the gateway or the backend in IntelliJ against a local database — fast feedback without a cluster. Set breakpoints in the extension points (service, change-handler, domain-event constructor), step through the business logic, and keep hot reload in the familiar IDE loop.

Use this path for anything that does not need the orchestrator: business rules, serialization, authorization decisions given claims, error mapping, idempotency keys, and clock or time logic with a fake clock.

A "unit test with Testcontainers" is really a narrow integration test. The win is still the test runner, the debugger, and automated cleanup — not production parity. You get database truth without platform truth.
"@
$dbgRight = @"
Attach the debugger to gateway and backend processes via port-forward in the local Kubernetes cluster — live inspection when the issue only shows under Kubernetes.

This surface covers service discovery and DNS, init containers, sidecars, shared volumes, resource limits that trigger OOMKills, and CPU throttling that only appears under cgroup pressure.

Reach for local Kubernetes when the failure depends on the orchestrator: networking identity, mounts, probes, scheduling, sidecars, and multi-pod coordination.
"@
$null = Set-ContentPlaceholderTitleBody $dbgCols[0] 'Local IntelliJ + testcontainers' $dbgLeft $SizeColumnBody
$null = Set-ContentPlaceholderTitleBody $dbgCols[1] 'Local Kubernetes stack' $dbgRight $SizeColumnBody
Set-Notes $s @"
Rahmen: Debugging als Mittel, den Use Case live in der Prototyp-Implementierung zu zeigen.
Links: IDE + Testcontainers — Datenbankwahrheit ohne Plattformwahrheit; Breakpoints in Extension Points.
Rechts: lokaler Kubernetes-Stack — wenn der Fehler vom Orchestrator abhängt (Netz, Mounts, Probes, Sidecars, Multi-Pod).
"@

# ========== SLIDE 4: Petclinic components ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Petclinic components'
$componentsSvg = Join-Path $ImagesRoot 'components.svg'
$null = Add-CenteredPicture $s $componentsSvg 0.5 0.95 12.333 5.4
Set-Notes $s ''

# ========== SLIDE 5: Extension points for business logic ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Extension points for business logic'
$null = Add-CardGrid $s @(
    @{ t = 'Dependent transactional propagation (bubble down)'; d = 'Dependent transactional change from parent to sibling with domain events and Change-Handler.' },
    @{ t = 'Dependent transactional aggregation (bubble up)'; d = 'Dependent transactional change from sibling to parent with domain events and Change-Handler.' },
    @{ t = 'Delegate business logic for queries'; d = 'GraphQL controllers read through repositories and batch mappings. Plan-optimized queries go through a service in one read-only transaction.' },
    @{ t = 'Delegate business logic for mutations'; d = 'Controller delegates to a service bean for GraphQL mutation in one transaction.' },
    @{ t = 'CRUD operation with before-transaction hook'; d = 'Controller for CRUD operations in the REST API.' },
    @{ t = 'CRUD operation with after-transaction hook'; d = 'Controller for CRUD operations in the REST API.' }
)
Set-Notes $s ''

# ========== SLIDE 6: Petclinic entity model ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Petclinic entity model'
$entitiesPng = Join-Path $ImagesRoot 'entities.png'
$null = Add-CenteredPicture $s $entitiesPng 0.5 0.95 12.333 5.4
Set-Notes $s ''

# ========== SLIDE 7: Use case — bubble down ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Dependent transactional propagation (bubble down)'
$bubbleDownQuote = Add-CenteredUseCaseQuote $s @"
A Sale can be cancelled. In such a case the cancel status of each Permission of a Product of this Sale must also be cancelled. The cancel flag in Sale and Permission must always be in sync, so that change must be in one transaction in the database.
"@
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$skillLabel = 'json-jpa-within-tx-callback-creator'
$docLabel = 'JsonJpa ChangeHandler'
$permissionLabel = 'Permission.java'
$saleLabel = 'Sale.java'
$eventLabel = 'SaleCancelledEvent'
$handlerLabel = 'SaleChangeHandler.java'
$linkFooter = @(
    "↪ $skillLabel",
    "↪ $docLabel",
    "↪ $permissionLabel",
    "↪ $saleLabel",
    "↪ $eventLabel",
    "↪ $handlerLabel"
) -join "`r"
$footerTop = $bubbleDownQuote.Bottom + 0.28
$footerBox = Add-TextBox $s $bubbleDownQuote.Left $footerTop 11.10 1.55 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $skillLabel "$repoBlob/.agents/skills/backend/json-jpa-within-tx-callback-creator/SKILL.md"
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-change-handler.adoc"
$null = Set-HyperlinkByLabel $footerTr $permissionLabel "$repoBlob/doc/backend/json-jpa-change-handler.adoc"
$null = Set-HyperlinkByLabel $footerTr $saleLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/Sale.java"
$null = Set-HyperlinkByLabel $footerTr $eventLabel "$repoBlob/doc/backend/json-jpa-change-handler.adoc"
$null = Set-HyperlinkByLabel $footerTr $handlerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleChangeHandler.java"
Set-Notes $s @"
Look-ahead auf der Folienfläche: Permission und SaleCancelledEvent sind im Prototyp noch nicht kodiert.
Links zu Permission/SaleCancelledEvent führen auf die Change-Handler-Dokumentation.
SaleChangeHandler im Prototyp deckt heute SaleTotalPriceEvent (bubble up) ab.
"@

# ========== SLIDE 8: Use case — bubble up ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Dependent transactional aggregation (bubble up)'
$bubbleUpQuote = Add-CenteredUseCaseQuote $s @"
A Sale has a computed value for the total price of all Products of this Sale. Whenever the amount or the price of a Product changes or a Product is added or removed, the total price of the Sale must be computed. Total prices must always reflect the sum of all prices x amount of all Products of this Sale, so that change must be in one transaction in the database.
"@
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$skillLabel = 'json-jpa-within-tx-callback-creator'
$docLabel = 'JsonJpa ChangeHandler'
$productLabel = 'Product.java'
$saleLabel = 'Sale.java'
$eventLabel = 'SaleTotalPriceEvent.java'
$handlerLabel = 'SaleChangeHandler.java'
$linkFooter = @(
    "↪ $skillLabel",
    "↪ $docLabel",
    "↪ $productLabel",
    "↪ $saleLabel",
    "↪ $eventLabel",
    "↪ $handlerLabel"
) -join "`r"
$footerTop = $bubbleUpQuote.Bottom + 0.28
$footerBox = Add-TextBox $s $bubbleUpQuote.Left $footerTop 11.10 1.55 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $skillLabel "$repoBlob/.agents/skills/backend/json-jpa-within-tx-callback-creator/SKILL.md"
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-change-handler.adoc"
$null = Set-HyperlinkByLabel $footerTr $productLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/product/Product.java"
$null = Set-HyperlinkByLabel $footerTr $saleLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/Sale.java"
$null = Set-HyperlinkByLabel $footerTr $eventLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/SaleTotalPriceEvent.java"
$null = Set-HyperlinkByLabel $footerTr $handlerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleChangeHandler.java"
Set-Notes $s ''

# ========== SLIDE 9: Use case — cross-table queries ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Delegate business logic for cross-table queries'
$crossTableQuote = Add-CenteredUseCaseQuote $s 'I need a cross-table query for the Gateway that returns a Sale with its related Contact and Location in one call to the backend — all data the incoming request needs, without follow-up round-trips. The GraphQL controller reads through repositories in a read-only transaction and resolves related records with batch mappings. Plain queries need no service.'
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$docLabel = 'JsonJpaGraphqlController'
$contactLabel = 'Contact.java'
$locationLabel = 'Location.java'
$saleLabel = 'Sale.java'
$controllerLabel = 'SaleGraphqlController.java'
$linkFooter = @(
    "↪ $docLabel",
    "↪ $contactLabel",
    "↪ $locationLabel",
    "↪ $saleLabel",
    "↪ $controllerLabel"
) -join "`r"
$footerTop = $crossTableQuote.Bottom + 0.28
$footerBox = Add-TextBox $s $crossTableQuote.Left $footerTop 11.10 1.55 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-graphql-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $contactLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/contact/Contact.java"
$null = Set-HyperlinkByLabel $footerTr $locationLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/location/Location.java"
$null = Set-HyperlinkByLabel $footerTr $saleLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/Sale.java"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleGraphqlController.java"
Set-Notes $s ''

# ========== SLIDE 10: Use case — plan-optimized queries ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Delegate business logic for plan-optimized queries'
$planOptQuote = Add-CenteredUseCaseQuote $s 'I have a well-optimized query that may return a lot of rows without stressing the database — for example sales of a given Location with computed invoicing status for a report. Delegate to a service that runs plan-tuned SQL in a short read-only transaction instead of chatty ORM graphs.'
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$docLabel = 'JsonJpaQueryController'
$invoiceLabel = 'Invoice.java'
$locationLabel = 'Location.java'
$saleLabel = 'Sale.java'
$builderLabel = 'QuerySaleByPointOfSaleBuilder.java'
$inputLabel = 'QuerySaleByPointOfSaleInput'
$payloadLabel = 'QuerySaleByPointOfSalePayload'
$controllerLabel = 'SaleQueryController.java'
$serviceLabel = 'SaleService.java'
$linkFooter = @(
    "↪ $docLabel",
    "↪ $invoiceLabel",
    "↪ $locationLabel",
    "↪ $saleLabel",
    "↪ $builderLabel",
    "↪ $inputLabel",
    "↪ $payloadLabel",
    "↪ $controllerLabel",
    "↪ $serviceLabel"
) -join "`r"
$footerTop = $planOptQuote.Bottom + 0.28
$footerBox = Add-TextBox $s $planOptQuote.Left $footerTop 11.10 2.20 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-query-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $invoiceLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/invoice/Invoice.java"
$null = Set-HyperlinkByLabel $footerTr $locationLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/location/Location.java"
$null = Set-HyperlinkByLabel $footerTr $saleLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/Sale.java"
$null = Set-HyperlinkByLabel $footerTr $builderLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/QuerySaleByPointOfSaleBuilder.java"
$null = Set-HyperlinkByLabel $footerTr $inputLabel "$repoBlob/openapi/retail.yaml"
$null = Set-HyperlinkByLabel $footerTr $payloadLabel "$repoBlob/openapi/retail.yaml"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleQueryController.java"
$null = Set-HyperlinkByLabel $footerTr $serviceLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleService.java"
Set-Notes $s ''

# ========== SLIDE 11: Use case — service for mutations ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Delegate business logic for mutations'
$mutationQuote = Add-CenteredUseCaseQuote $s @"
I need a cross-table GraphQL mutation to create a new Sale with customer contact and point-of-sale location. Create new contact if customer contact details are provided, lookup existing contact if id is supplied. Create new location if point-of-sale location details are provided, lookup existing location if id is supplied.
"@
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$docLabel = 'JsonJpaGraphqlController'
$contactLabel = 'Contact.java'
$locationLabel = 'Location.java'
$saleLabel = 'Sale.java'
$inputLabel = 'CreateSaleInput'
$payloadLabel = 'CreateSalePayload'
$controllerLabel = 'SaleGraphqlController.java'
$serviceLabel = 'SaleService.java'
$linkFooter = @(
    "↪ $docLabel",
    "↪ $contactLabel",
    "↪ $locationLabel",
    "↪ $saleLabel",
    "↪ $inputLabel",
    "↪ $payloadLabel",
    "↪ $controllerLabel",
    "↪ $serviceLabel"
) -join "`r"
$footerTop = $mutationQuote.Bottom + 0.28
$footerBox = Add-TextBox $s $mutationQuote.Left $footerTop 11.10 2.00 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-graphql-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $contactLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/contact/Contact.java"
$null = Set-HyperlinkByLabel $footerTr $locationLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/location/Location.java"
$null = Set-HyperlinkByLabel $footerTr $saleLabel "$repoBlob/lib/backend-api/src/main/java/esy/api/sale/Sale.java"
$null = Set-HyperlinkByLabel $footerTr $inputLabel "$repoBlob/openapi/retail.yaml"
$null = Set-HyperlinkByLabel $footerTr $payloadLabel "$repoBlob/openapi/retail.yaml"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleGraphqlController.java"
$null = Set-HyperlinkByLabel $footerTr $serviceLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleService.java"
Set-Notes $s ''

# ========== SLIDE 12: Use case — complex validation ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'CRUD operation with complex validation'
$validationQuote = Add-CenteredUseCaseQuote $s 'I have the requirement for a complex validation in the POST operation that cannot be implemented with bean validation annotations (e.g. @NotBlank or @Positive). The Before-Transaction-Hook delegates to a service for the complex validation, continues with the persistence operation if conditions are met, fails with exception otherwise.'
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$skillLabel = 'json-jpa-before-tx-callback-creator'
$docLabel = 'JsonJpaRestController'
$controllerLabel = 'SaleRestController'
$linkFooter = @("↪ $skillLabel", "↪ $docLabel", "↪ $controllerLabel") -join "`r"
$footerBox = Add-TextBox $s $validationQuote.Left ($validationQuote.Bottom + 0.28) 11.10 0.95 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $skillLabel "$repoBlob/.agents/skills/backend/json-jpa-before-tx-callback-creator/SKILL.md"
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-rest-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleRestController.java"
Set-Notes $s ''

# ========== SLIDE 13: Use case — heavy computation ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'CRUD operation with heavy computation'
$computeQuote = Add-CenteredUseCaseQuote $s 'I have a heavy computation in a POST operation that should not run in the persistence operation to keep transactions short. The Before-Transaction-Hook delegates to a service for the complex computation and continues with the persistence operation.'
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$skillLabel = 'json-jpa-before-tx-callback-creator'
$docLabel = 'JsonJpaRestController'
$controllerLabel = 'SaleRestController'
$linkFooter = @("↪ $skillLabel", "↪ $docLabel", "↪ $controllerLabel") -join "`r"
$footerBox = Add-TextBox $s $computeQuote.Left ($computeQuote.Bottom + 0.28) 11.10 0.95 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $skillLabel "$repoBlob/.agents/skills/backend/json-jpa-before-tx-callback-creator/SKILL.md"
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-rest-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleRestController.java"
Set-Notes $s ''

# ========== SLIDE 14: Use case — invalidate cache ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'CRUD operation invalidates cache'
$cacheQuote = Add-CenteredUseCaseQuote $s 'After a successful PATCH operation on the Sale entity I want to invalidate the cache holding the outdated instance of the Sale entity.'
$repoBlob = 'https://github.com/robertbruckbauer/petclinic/blob/master'
$skillLabel = 'json-jpa-after-tx-callback-creator'
$docLabel = 'JsonJpaRestController'
$controllerLabel = 'SaleRestController'
$linkFooter = @("↪ $skillLabel", "↪ $docLabel", "↪ $controllerLabel") -join "`r"
$footerBox = Add-TextBox $s $cacheQuote.Left ($cacheQuote.Bottom + 0.28) 11.10 0.95 $linkFooter $SizeColumnBody $false $Mid $ppAlignLeft
$footerTr = $footerBox.TextFrame.TextRange
$null = Set-HyperlinkByLabel $footerTr $skillLabel "$repoBlob/.agents/skills/backend/json-jpa-after-tx-callback-creator/SKILL.md"
$null = Set-HyperlinkByLabel $footerTr $docLabel "$repoBlob/doc/backend/json-jpa-rest-controller.adoc"
$null = Set-HyperlinkByLabel $footerTr $controllerLabel "$repoBlob/lib/backend-data/src/main/java/esy/backend/sale/SaleRestController.java"
Set-Notes $s ''

# ========== SLIDE 15: Agenda reprise — Meet agent Smith (stop 2 yellow) ==========
$s = Add-TodaysJourneySlide $pres '' 2

# ========== SLIDE 16: The best code is the code never written ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'The best code is the code never written.'
$leanCode = @(
    'Ask the following questions:',
    '- Does this need to exist at all?',
    '  Skip it (YAGNI principle).',
    '- Already in this codebase?',
    '  Reuse it.',
    '- Native platform feature covers it?',
    '  Use it.',
    '- Already-installed dependency solves it?',
    '  Use it.'
) -join "`r"
$leanBox = Add-CodeFragment $s $leanCode
$leanCodeWidth = $leanBox.Width
foreach ($boldLabel in @(
    'Does this need to exist at all?',
    'Already in this codebase?',
    'Native platform feature covers it?',
    'Already-installed dependency solves it?'
)) {
    $idx = $leanBox.Code.TextFrame.TextRange.Text.IndexOf($boldLabel)
    if ($idx -ge 0) {
        $range = $leanBox.Code.TextFrame.TextRange.Characters($idx + 1, $boldLabel.Length)
        $range.Font.Bold = $msoTrue
        $range.Font.Name = 'Consolas'
    }
}
Set-Notes $s ''

# ========== SLIDE 17: Truth model and precedence ==========
$s = Add-SlideFromLayout $pres 'Title only'
Set-TitleText $s 'Truth model and precedence'
$truthCode = @(
    'When two artifacts disagree, resolve in this order:',
    '1. Code and tests',
    '   the ground truth.',
    '2. arc42/',
    '   the bird''s-eye view with constraints and decisions.',
    '3. doc/',
    '   the implementation guides.',
    '4. openapi/',
    '   the contracts for the external APIs.',
    '5. openspec/',
    '   the normative contract with requirements and scenarios.',
    '6. obsidian/',
    '   the explanatory knowledge graph written only by agents.'
) -join "`r"
$truthBox = Add-CodeFragment $s $truthCode $SizeCode $leanCodeWidth
foreach ($boldLabel in @(
    'Code and tests',
    'arc42/',
    'doc/',
    'openapi/',
    'openspec/',
    'obsidian/'
)) {
    $idx = $truthBox.Code.TextFrame.TextRange.Text.IndexOf($boldLabel)
    if ($idx -ge 0) {
        $range = $truthBox.Code.TextFrame.TextRange.Characters($idx + 1, $boldLabel.Length)
        $range.Font.Bold = $msoTrue
        $range.Font.Name = 'Consolas'
    }
}
Set-Notes $s ''

# ========== SLIDE 18: Programming (Three content grey) ==========
$s = Add-SlideFromLayout $pres 'Three content grey'
Set-TitleText $s 'Programming'
$roleQ = Add-RoleLeadQuote $s 'The agent works in the role Developer.'
$cols = @(Get-ContentPlaceholders $s)
if ($cols.Count -ge 3) {
    Push-ContentPlaceholdersBelow $s ($roleQ.Bottom + 0.14)
    $null = Set-ContentPlaceholderTitleBody $cols[0] 'Broad foundation' 'I start from a broad foundation of knowledge and look up online documentation when I need to refine it. On that ground I apply our skills — our ideas and special paths for implementation.' $SizeColumnBody 'I stay effective on known patterns and still learn the project-specific way of working.'
    $null = Set-ContentPlaceholderTitleBody $cols[1] 'Skills as playbooks' 'I follow the task as a structured playbook so my steps stay consistent and the context stays manageable.' $SizeColumnBody 'I deliver repeatable work without overflowing context or inventing a parallel process.'
    $null = Set-ContentPlaceholderTitleBody $cols[2] '(c)lean guidance' 'I treat OpenSpec requirements and scenarios as the functional goal. I keep code lean and readable, follow clean-coding patterns and proven structures, and use guides for explanations and fragments for productive code and tests.' $SizeColumnBody 'I ship simple, guide-aligned code and tests instead of ad-hoc inventiveness.'
} else {
    $null = Add-CardGrid $s @(
        @{ t = 'Broad foundation'; d = 'I start from broad knowledge and refine it from documentation, then apply our skills. I remain effective on known patterns and learn the project-specific way.' },
        @{ t = 'Skills as playbooks'; d = 'I follow structured playbooks so steps stay consistent and context stays manageable.' },
        @{ t = '(c)lean guidance'; d = 'I use OpenSpec as the functional goal and guides for lean code and tests. I avoid ad-hoc inventiveness.' }
    )
}
Set-Notes $s @"
Zusatz für den Vortrag:
- Clean coding: Third-Party-Bibliotheken statt Eigenbau bevorzugen.
- Bekannte Clean-Coding-Praktiken und Prinzipien, die Guides und Reviews stützen können: SOLID; DRY; YAGNI; Boy Scout Rule; aussagekräftige Namen; kleine Funktionen; eine Verantwortlichkeit pro Einheit; flache Verschachtelung; Fehler früh und klar behandeln; Tests nah am Verhalten; keine toten Kommentare — Code spricht.
- Guides decken produktiven Code und Tests in einer ausbalancierten Testpyramide ab.
- Bei zu großem Context wird der Agent inkonsistent — Skills halten die Aufgabe klein.
- Bei Bedarf durchsucht er die gesamte Codebasis, nicht nur eine Datei.
"@

# ========== SLIDE 19: Reviewing (Three content grey) ==========
$s = Add-SlideFromLayout $pres 'Three content grey'
Set-TitleText $s 'Reviewing'
$roleQ = Add-RoleLeadQuote $s 'The agent works in the role Reviewer.'
$revCols = @(Get-ContentPlaceholders $s)
if ($revCols.Count -ge 3) {
    Push-ContentPlaceholdersBelow $s ($roleQ.Bottom + 0.14)
    $null = Set-ContentPlaceholderTitleBody $revCols[0] 'Implementation guides and base classes' 'I treat implementation guides and base classes (e.g. JsonJpaEntity) as binding rules. In a product project I use base classes as-is; I change them only in the template project.' $SizeColumnBody 'Reviews catch unauthorized base-class edits.'
    $null = Set-ContentPlaceholderTitleBody $revCols[1] 'Extension points only' 'I look for individual business logic only in documented extension points (REST before/after callbacks, domain events, change handlers, and services).' $SizeColumnBody 'Logic outside those points is a finding.'
    $null = Set-ContentPlaceholderTitleBody $revCols[2] 'Normative and architecture' 'I check the change against OpenSpec requirements and scenarios, and against goals, solution strategies, and architecture decisions in arc42/.' $SizeColumnBody 'Drift from normative or architectural intent is flagged.'
} else {
    $null = Add-CardGrid $s @(
        @{ t = 'Implementation guides and base classes'; d = 'I treat guides and base classes as binding rules.' },
        @{ t = 'Extension points only'; d = 'I look for individual business logic only in documented extension points: REST before/after callbacks, domain events, change handlers, and services.' },
        @{ t = 'Normative and architecture'; d = 'I check changes against OpenSpec and the architecture decisions in arc42/.' }
    )
}
Set-Notes $s @"
Der Agent arbeitet in der Rolle „Reviewer“.

Der Agent bekommt den Rahmen durch Implementation Guides und die passend dazu bereitgestellten Basisklassen (z. B. JsonJpaEntity).
Er weiß, dass er in einem Produktprojekt die Basisklassen verwenden muss, wie sie sind. Änderungen an den Basisklassen sind nur im Vorlageprojekt erlaubt.
Er weiß, dass er individuelle Business-Logik nur in den dokumentierten Extension Points (Before-/After-Callbacks der REST-Controller, Domain Events, Change-Handler, Services) findet — und auch nur dort erwartet.
Er kennt die normativen Vorgaben durch Requirements und Scenarios.
Er kennt Rahmenbedingungen (Goals, Solution Strategies) und Architekturentscheidungen in arc42/ in diesem Repository.
"@

# ========== SLIDE 20: Refactoring (Three content grey) ==========
$s = Add-SlideFromLayout $pres 'Three content grey'
Set-TitleText $s 'Refactoring'
$roleQ = Add-RoleLeadQuote $s 'The agent works in the role Developer.'
$refCols = @(Get-ContentPlaceholders $s)
if ($refCols.Count -ge 3) {
    Push-ContentPlaceholdersBelow $s ($roleQ.Bottom + 0.14)
    $null = Set-ContentPlaceholderTitleBody $refCols[0] 'Skills and implementation guides' 'I follow skills and implementation guides as the instructions for how programming is done.' $SizeColumnBody 'Refactors stay on the same playbook as new work.'
    $null = Set-ContentPlaceholderTitleBody $refCols[1] 'Detect drift' 'I read existing code and compare it to current or updated implementation guides.' $SizeColumnBody 'I report where the code has drifted from the rules.'
    $null = Set-ContentPlaceholderTitleBody $refCols[2] 'Retroactive improve' 'I apply updated ideas from implementation guides back onto existing code.' $SizeColumnBody 'Older modules catch up to the current guide without inventing a parallel style.'
} else {
    $null = Add-CardGrid $s @(
        @{ t = 'Skills and implementation guides'; d = 'I follow skills and guides as programming instructions.' },
        @{ t = 'Detect drift'; d = 'I compare existing code with current or updated guides.' },
        @{ t = 'Retroactive improve'; d = 'I apply updated guide ideas back onto existing code.' }
    )
}
Set-Notes $s @"
Der Agent arbeitet in der Rolle „Developer“.

Er kennt die Skills und Implementation Guides und weiß, wie programmiert wird.
Er kann den existierenden Code lesen und verstehen und kann erkennen, ob er von einem bestehenden oder aktualisierten Implementation Guide abweicht.
Er kann neue Ideen in Implementation Guides rückwirkend auch auf existierenden Code anwenden und ihn damit besser machen.
"@

# ========== SLIDE 21: Coaching (Three content grey) ==========
$s = Add-SlideFromLayout $pres 'Three content grey'
Set-TitleText $s 'Coaching'
$roleQ = Add-RoleLeadQuote $s 'The agent works in the role Tutor.'
$coachCols = @(Get-ContentPlaceholders $s)
if ($coachCols.Count -ge 3) {
    Push-ContentPlaceholdersBelow $s ($roleQ.Bottom + 0.14)
    $null = Set-ContentPlaceholderTitleBody $coachCols[0] 'Frequently asked questions' 'I answer questions about the whole system from the instructions and knowledge I am allowed to use.' $SizeColumnBody 'The team gets a consistent explanation instead of tribal memory.'
    $null = Set-ContentPlaceholderTitleBody $coachCols[1] 'Normative and architecture' 'I ground answers in OpenSpec requirements and scenarios, and in goals, solution strategies, and architecture decisions in arc42/.' $SizeColumnBody 'Coaching stays aligned with normative intent.'
    $null = Set-ContentPlaceholderTitleBody $coachCols[2] 'Implementation guides and pitfalls' 'I coach from skills and implementation guides, help inside extension points, and call out known pitfalls (e.g. performance, resilience) from available knowledge.' $SizeColumnBody 'The learner ships in the right place and avoids known traps.'
} else {
    $null = Add-CardGrid $s @(
        @{ t = 'Frequently asked questions'; d = 'I answer system questions from allowed instructions and knowledge.' },
        @{ t = 'Normative and architecture'; d = 'I ground answers in OpenSpec and the architecture decisions in arc42/.' },
        @{ t = 'Implementation guides and pitfalls'; d = 'I coach from guides and flag known pitfalls in extension points.' }
    )
}
Set-Notes $s @"
Der Agent arbeitet in der Rolle „Tutor“.

Er beantwortet Fragen zum gesamten System.
Er kennt die normativen Vorgaben durch Requirements und Scenarios.
Er kennt Rahmenbedingungen (Goals, Solution Strategies) und Architekturentscheidungen in arc42/ in diesem Repository.
Er kennt die Skills und Implementation Guides und weiß, wie programmiert wird.
Er hilft bei der Lösung von Problemen in den Extension Points, wo sich die individuelle Business-Logik befindet. Er kennt die Fallstricke dort (z. B. bezüglich Performance oder Resilience), weil es Wissen in seinem Knowledge dazu gibt, und kann darauf hinweisen.
"@

# ========== SLIDE 22: Agenda reprise — Observability (stop 3 yellow) ==========
$s = Add-TodaysJourneySlide $pres '' 3

# ========== SLIDES 23-25: Observability detailing (title only, empty body) ==========
foreach ($obsTitle in @(
    'Cross-cutting Telemetry with Spring-Boot starter',
    'Monitoring performance facts',
    'Monitoring business facts'
)) {
    $s = Add-SlideFromLayout $pres 'Title only'
    Set-TitleText $s $obsTitle
    Set-Notes $s ''
}

# Save (overwrite in place; if locked, stop — do not fall back to .new.pptx)
$slideCount = $pres.Slides.Count
$savePath = $OutputPath
try {
    Write-Host "Saving to $savePath"
    $pres.SaveAs($savePath, $ppSaveAsOpenXMLPresentation)
} catch {
    Write-Error @"
Cannot save '$savePath' — the file is locked.
Close PowerPoint (and any other app holding the deck) to release the file, then re-run build-pptx.ps1.
"@
    try { $pres.Close() } catch {}
    try { $ppt.Quit() } catch {}
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($pres) | Out-Null
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($ppt) | Out-Null
    [GC]::Collect()
    [GC]::WaitForPendingFinalizers()
    exit 1
}
$pres.Close()
$ppt.Quit()
[System.Runtime.InteropServices.Marshal]::ReleaseComObject($pres) | Out-Null
[System.Runtime.InteropServices.Marshal]::ReleaseComObject($ppt) | Out-Null
[GC]::Collect()
[GC]::WaitForPendingFinalizers()
Write-Host ("Done. Slides={0} SizeKB={1:N0} Path={2}" -f $slideCount, ((Get-Item $savePath).Length / 1KB), $savePath)

