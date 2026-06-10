#!/usr/bin/env python3
import re, os, glob

dist      = os.path.join(os.path.dirname(__file__), '..', 'dist', 'spa')
assets    = os.path.join(dist, 'assets')
html_path = os.path.join(dist, 'index.html')

# Fix font-display
for css_file in glob.glob(os.path.join(assets, '*.css')):
    with open(css_file) as f: css = f.read()
    new = css.replace('font-display:block', 'font-display:swap')
    new = re.sub(r'(@font-face\{font-family:Material Design Icons;)(?!font-display)', r'\1font-display:swap;', new)
    if new != css:
        with open(css_file, 'w') as f: f.write(new)
        print(f"Fixed font-display: {os.path.basename(css_file)}")

# Critical CSS to prevent CLS:
# 1. Pre-size the header exactly as Quasar will render it
# 2. Reserve icon space to prevent text jumping
# 3. Prevent transitions on first paint
CRITICAL = (
    "<style>"
    "body{margin:0;font-family:'Roboto',sans-serif}"
    "#q-app{min-height:100vh;display:flex;flex-direction:column}"
    # Pre-size header to exact Quasar dimensions (50px toolbar)
    ".q-header{min-height:50px;contain:layout}"
    # Prevent any transition-based CLS on load
    ".q-layout__section--marginal{transition:none!important}"
    # Prevent chip from causing reflow when rendered
    ".q-chip{display:inline-flex;align-items:center}"
    # Stable icon dimensions before font loads
    ".material-icons,.q-icon{width:1em;height:1em;display:inline-flex}"
    "</style>"
)

with open(html_path) as f: html = f.read()
# Remove old style tag if present
html = re.sub(r'<style>[^<]+</style>', '', html)
html = html.replace('<head>', f'<head>{CRITICAL}', 1)
with open(html_path, 'w') as f: f.write(html)
print("Injected CLS-prevention critical CSS")
print("Done.")
