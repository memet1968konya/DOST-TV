set -eu
mark=$(sed '1d;$d' mark.svg)
word='<text x="0" y="76" font-family="DejaVu Sans" font-weight="bold" font-size="94" fill="#faf4de">MEVLANA<tspan fill="#f8c36a"> ONE</tspan></text>'
tag='<text x="13" y="132" font-family="DejaVu Sans" font-weight="bold" font-size="30" letter-spacing="10.6" fill="#aff2cb">STREAMING TECHNOLOGY</text>'
svg(){ echo "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"$1\" height=\"$2\" viewBox=\"0 0 $1 $2\">$3</svg>" > temp.svg
inkscape temp.svg --export-text-to-path --export-plain-svg --export-filename="$4.svg" 2>/dev/null
inkscape "$4.svg" --export-width="$5" --export-filename="$4.png" 2>/dev/null
}
bg='<rect width="100%" height="100%" fill="#061426"/>'
svg 1080 290 "<g transform='translate(-63 -47) scale(.5)'>$mark</g><g transform='translate(316 75)'>$word$tag</g>" horizontal 1080
svg 850 760 "<g transform='translate(-11 -108)'>$mark</g><g transform='translate(46 588)'>$word$tag</g>" vertical 440
svg 800 450 "$bg<g transform='translate(162 -46) scale(.54)'>$mark</g><g transform='translate(57 312) scale(.91)'>$word$tag</g>" banner 800
svg 432 432 "$bg<g transform='translate(-67 -32) scale(.64)'>$mark</g>" icon 432
svg 432 432 "<g transform='translate(31 54) scale(.42)'>$mark</g>" foreground 432
svg 1600 900 "<defs><radialGradient id='sky' cx='.2' cy='0' r='1'><stop stop-color='#103b40'/><stop offset='.85' stop-color='#061426'/></radialGradient></defs><rect width='100%' height='100%' fill='url(#sky)'/>" navy 1600
convert navy.png -quality 94 navy.jpg
svg 986 540 "$bg<g transform='translate(358 0) scale(.31)'>$mark</g><g text-anchor='middle' font-family='DejaVu Sans' x='493'><text x='493' y='291' font-size='51' font-weight='bold' fill='#f8c36a'>Kanal Bakımda</text><text x='493' y='366' font-size='35' fill='#faf4de'>Sender in Wartung</text><text x='493' y='426' font-size='31' fill='#aff2cb'>Channel under maintenance</text></g>" offline 986
