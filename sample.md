# Getting Started with StudyShelf

Welcome to the **StudyShelf** markdown test document. This file exists so you can
verify scrolling, formatting, math rendering, and code highlighting in the built-in
reader. Scroll up and down to confirm the layout stays stable.

## What this file contains

Below you will find examples of the markdown features the reader supports:

- **Bold** text and *italic* text
- `inline code` snippets
- [links](https://example.com) to external pages
- Ordered and unordered lists
- Tables, blockquotes, and code blocks
- LaTeX math via `$...$` and `$$...$$`

### Lists

Unordered list:

- First item
- Second item with **bold** text
- Third item with a `code span`
  - Nested item one
  - Nested item two

Ordered list:

1. Step one
2. Step two
3. Step three

### A table

| Feature | Supported | Notes |
| --- | --- | --- |
| Headings | Yes | H1 through H6 |
| Tables | Yes | GFM style |
| Task lists | Yes | - [x] done |
| Strikethrough | Yes | ~~gone~~ |
| Footnotes | Yes | [^1] |
| Math | Yes | $...$ and $$...$$ |

Footnote reference: a note[^1]

[^1]: This is the footnote body.

### Blockquote

> This is a blockquote.
> It can span multiple lines.
>
> > And a nested quote.

### Code block

```kotlin
fun main() {
    val greeting = "Hello, markdown!"
    println(greeting)
}
```

```python
def add(a, b):
    return a + b

print(add(2, 3))
```

### Inline math and display math

The quadratic formula is $x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}$.

A display block:

$$
\int_0^1 x^2 \, dx = \frac{1}{3}
$$

And an aligned expression:

$$
\begin{aligned}
(a + b)^2 &= a^2 + 2ab + b^2 \
(a - b)^2 &= a^2 - 2ab + b^2
\end{aligned}
$$

### Links and images

A [relative link](#getting-started-with-studyshelf) and an
[external link](https://developer.android.com).

![Placeholder image](data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=)

### Horizontal rule

---

## Long scrolling section

To make scrolling obvious, this section repeats filler text so the document is
tall enough to scroll on a small screen. Keep reading past this point to confirm
the viewport follows your gestures and that the page does not jump unexpectedly.

Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor
incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis
nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.

Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu
fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in
culpa qui officia deserunt mollit anim id est laborum.

Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium
doloremque laudantium, totam rem aperiam, eaque ipsa quae ab illo inventore
veritatis et quasi architecto beatae vitae dicta sunt explicabo.

Nemo enim ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugit, sed
quia consequuntur magni dolores eos qui ratione voluptatem sequi nesciunt.

## More headings and structure

### Subheading one

Some text under the first subheading. It wraps across multiple lines so you can
check line height, spacing, and text selection behavior while scrolling.

### Subheading two

Another paragraph with a mix of **emphasis**, *emphasis*, `code`, and a
[link](https://example.com). This ensures the reader handles inline formatting
at different scroll positions.

### Subheading three

A short paragraph. Then a list again:

- Alpha
- Beta
- Gamma
- Delta

### Subheading four

Final filler paragraph to extend the document further. The goal is to give you
enough content to test smooth scrolling, edge behavior, and that the markdown
renderer keeps up as you move through the document.
