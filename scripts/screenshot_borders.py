"""
Add borders to application screenshots for GitHub documentation.
"""

from pathlib import Path
from PIL import Image, ImageOps


PROJECT_ROOT = Path(__file__).resolve().parent.parent
SCREENSHOTS_DIR = PROJECT_ROOT / "docs" / "screenshots"

BORDER_WIDTH = 4
BORDER_COLOR = "#64748B"


def add_border(path: Path) -> None:
    """Add a border unless the screenshot already has one."""

    with Image.open(path) as source:
        image = source.convert("RGB")

    border_rgb = tuple(bytes.fromhex(BORDER_COLOR.lstrip("#")))

    if image.getpixel((0, 0)) == border_rgb:
        print(f"Skipped (already framed): {path.name}")
        return

    framed = ImageOps.expand(
        image,
        border=BORDER_WIDTH,
        fill=BORDER_COLOR
    )

    framed.save(path)

    print(f"Updated: {path.name}")


def main() -> None:
    """Process all PNG screenshots in the documentation directory."""

    for path in sorted(SCREENSHOTS_DIR.glob("*.png")):
        add_border(path)


if __name__ == "__main__":
    main()
