"""Refresh the Java inventory and render the final domain model as a PDF."""

from __future__ import annotations

import os
import pathlib
import shutil
import subprocess
import textwrap

import markdown
import pymupdf


ROOT = pathlib.Path(__file__).resolve().parents[1]
SOURCE = ROOT / "src" / "main" / "java"
DOCUMENT = ROOT / "docs" / "design" / "domain-model-final.md"
PDF = DOCUMENT.with_suffix(".pdf")
MARKER = "## پیوست: فهرست دقیق کلاس‌ها"

def find_javap() -> str:
    on_path = shutil.which("javap")
    if on_path:
        return on_path
    candidates = []
    if os.environ.get("JAVA_HOME"):
        candidates.append(pathlib.Path(os.environ["JAVA_HOME"]) / "bin" / "javap.exe")
    java_root = pathlib.Path(r"C:\Program Files\Java")
    if java_root.is_dir():
        candidates.extend(java_root.glob("jdk-*/bin/javap.exe"))
    for candidate in candidates:
        if candidate.is_file():
            return str(candidate)
    raise RuntimeError("JDK javap was not found; set JAVA_HOME or add it to PATH")


def run(*args: str) -> str:
    result = subprocess.run(args, cwd=ROOT, check=True, text=True, capture_output=True)
    return result.stdout


def java_inventory(classes: pathlib.Path) -> str:
    sections = []
    for package, heading in (
        ("model", "Model"),
        ("service", "Service"),
        ("cli", "CLI"),
        (None, "Main and demo data"),
    ):
        directory = SOURCE / "org" / "example"
        files = sorted((directory / package).glob("*.java")) if package else sorted(directory.glob("*.java"))
        names = ["org.example." + (package + "." if package else "") + p.stem for p in files]
        output = run(find_javap(), "-private", "-classpath", str(classes), *names)
        output = output.replace("org.example.model.", "")
        output = output.replace("org.example.service.", "")
        output = output.replace("org.example.cli.", "")
        lines = [line for line in output.splitlines()
                 if not line.startswith("Compiled from") and "lambda$" not in line]
        sections.extend((f"### {heading}", "", "```text", *lines, "```", ""))
    return "\n".join(sections)


def append_api_pages(pdf: pymupdf.Document, inventory: str) -> None:
    page = None
    y = 0.0
    section = ""
    for line in inventory.splitlines():
        if line.startswith("### "):
            section = line[4:]
            page = None
            continue
        if not line or line.startswith("```"):
            continue
        for part in textwrap.wrap(line, width=112, break_long_words=False,
                                  break_on_hyphens=False) or [""]:
            if page is None or y > 790:
                page = pdf.new_page(width=595, height=842)
                page.insert_text((42, 42), f"API inventory: {section}",
                                 fontsize=13, fontname="helv", color=(0.08, 0.25, 0.35))
                page.draw_line((42, 50), (553, 50), color=(0.08, 0.25, 0.35))
                y = 67
            page.insert_text((42, y), part, fontsize=7.1, fontname="cour")
            y += 9.2


def main() -> None:
    source_files = sorted(SOURCE.rglob("*.java"))
    temporary = ROOT / ".domain-model-build"
    temporary.mkdir(exist_ok=True)
    classes = temporary / "classes"
    classes.mkdir(exist_ok=True)
    run("javac", "--release", "17", "-encoding", "UTF-8", "-d", str(classes),
            *(str(p) for p in source_files))
    document = DOCUMENT.read_text(encoding="utf-8").split(MARKER, 1)[0]
    document += MARKER + "\n\n"
    document += ("این فهرست از نسخهٔ فعلی کد تولید شده و شامل فیلدها و "
                     "امضاهای متدهاست. نام بسته‌های تکراری کوتاه شده است.\n\n")
    inventory = java_inventory(classes)
    document += inventory
    DOCUMENT.write_text(document, encoding="utf-8")

    rendered = markdown.markdown(document.split(MARKER, 1)[0],
                                 extensions=["tables", "fenced_code"])
    html = """<!doctype html><html lang="fa" dir="rtl"><head>
<meta charset="utf-8"><style>
@page { size: A4; margin: 18mm 16mm; }
body { font-family: Arial, sans-serif; font-size: 11pt; line-height: 1.65; color: #17212b; }
h1,h2,h3 { color: #163d59; page-break-after: avoid; }
h1 { font-size: 21pt; border-bottom: 2px solid #163d59; padding-bottom: 8px; }
h2 { font-size: 15pt; margin-top: 24px; }
h3 { font-size: 12pt; }
table { border-collapse: collapse; width: 100%; font-size: 9pt; margin: 12px 0; }
th,td { border: 1px solid #9aa9b5; padding: 5px 7px; vertical-align: top; }
th { background: #e8f0f5; }
tr { page-break-inside: avoid; }
code,pre { direction: ltr; unicode-bidi: isolate; font-family: Consolas, monospace; }
pre { background: #f3f6f8; padding: 9px; white-space: pre-wrap; overflow-wrap: anywhere;
      font-size: 7.5pt; line-height: 1.35; }
li { margin-bottom: 4px; }
</style></head><body>""" + rendered + "</body></html>"
    story = pymupdf.Story(html=html)
    page = pymupdf.paper_rect("a4")
    content = pymupdf.Rect(45, 45, page.width - 45, page.height - 45)
    rendered_pdf = story.write_with_links(lambda number, filled: (page, content, None))
    append_api_pages(rendered_pdf, inventory)
    rendered_pdf.save(PDF)
    document_pdf = pymupdf.open(PDF)
    text = "\n".join(page.get_text() for page in document_pdf)
    for name in ("PasswordResetService", "InventoryService", "OrderPaymentService", "DemoData"):
        if name not in text:
            raise RuntimeError(f"Final PDF is missing {name}")
    print(f"Created {PDF.name}: {len(document_pdf)} pages")


if __name__ == "__main__":
    main()
