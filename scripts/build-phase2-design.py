"""Assemble the phase-two design PDF from Markdown and rendered UML SVGs.

Render changed .puml files with PlantUML first. This script never modifies Git.
Requires the already-used ``markdown`` and ``pymupdf`` Python packages.
"""

from __future__ import annotations

from pathlib import Path

import markdown
import pymupdf


ROOT = Path(__file__).resolve().parents[1]
DESIGN = ROOT / "docs" / "design"
SOURCE = DESIGN / "phase2-design.md"
OUTPUT = DESIGN / "phase2-design.pdf"
UML = DESIGN / "uml"

FIGURES = [
    ("Class diagram: domain", "class-domain.svg", "a3-landscape"),
    ("Class diagram: services", "class-services.svg", "a3-landscape"),
    ("Object diagram", "object-paid-order.svg", "a4-landscape"),
    ("Activity diagram", "activity-checkout-payment.svg", "a3-portrait"),
    ("Component diagram", "component.svg", "a3-landscape"),
    ("Deployment diagram", "deployment.svg", "a4-landscape"),
    ("Bonus sequence diagram", "sequence-pay-pending-order.svg", "a2-landscape"),
]

SIZES = {
    "a4-landscape": (842, 595),
    "a3-landscape": (1191, 842),
    "a3-portrait": (842, 1191),
    "a2-landscape": (1684, 1191),
}


def narrative() -> pymupdf.Document:
    html_body = markdown.markdown(
        SOURCE.read_text(encoding="utf-8"), extensions=["tables", "fenced_code"]
    )
    html = """<!doctype html><html lang="fa" dir="rtl"><head><meta charset="utf-8">
    <style>
      body {font-family: Arial, sans-serif; font-size: 10.5pt; line-height: 1.65;
            color: #17212b;}
      h1,h2 {color: #163d59; page-break-after: avoid;}
      h1 {font-size: 20pt; border-bottom: 2px solid #163d59; padding-bottom: 8px;}
      h2 {font-size: 14pt; margin-top: 20px;}
      table {border-collapse: collapse; width: 100%; font-size: 9pt; margin: 10px 0;}
      th,td {border: 1px solid #9aa9b5; padding: 5px 7px; vertical-align: top;}
      th {background: #e8f0f5;}
      tr {page-break-inside: avoid;}
      code {direction: ltr; unicode-bidi: isolate; font-family: Consolas, monospace;}
      p,li {margin-bottom: 7px;}
    </style></head><body>""" + html_body + "</body></html>"
    story = pymupdf.Story(html=html)
    page = pymupdf.paper_rect("a4")
    content = pymupdf.Rect(43, 42, page.width - 43, page.height - 42)
    return story.write_with_links(lambda _number, _filled: (page, content, None))


def append_figure(report: pymupdf.Document, title: str, name: str, size: str) -> None:
    source = UML / name
    if not source.is_file():
        raise FileNotFoundError(f"Render {source.with_suffix('.puml')} to SVG first")
    svg = pymupdf.open(source)
    vector_pdf = pymupdf.open(stream=svg.convert_to_pdf(), filetype="pdf")
    width, height = SIZES[size]
    page = report.new_page(width=width, height=height)
    page.insert_text((38, 27), title, fontsize=11, fontname="helv",
                     color=(0.08, 0.25, 0.35))
    figure_area = pymupdf.Rect(30, 42, width - 30, height - 33)
    page.show_pdf_page(figure_area, vector_pdf, 0, keep_proportion=True)
    page.insert_text((38, height - 16), f"Source: docs/design/uml/{name}",
                     fontsize=7, fontname="helv", color=(0.35, 0.4, 0.45))


def main() -> None:
    report = narrative()
    figure_start = len(report) + 1
    toc = [[1, "Design report and SOLID summary", 1]]
    for index, (title, name, size) in enumerate(FIGURES):
        append_figure(report, title, name, size)
        toc.append([1, title, figure_start + index])
    report.set_toc(toc)
    report.save(OUTPUT, garbage=4, deflate=True)
    check = pymupdf.open(OUTPUT)
    if len(check) < len(FIGURES) + 1:
        raise RuntimeError("The final PDF is missing pages")
    print(f"Created {OUTPUT}: {len(check)} pages, {OUTPUT.stat().st_size} bytes")


if __name__ == "__main__":
    main()
