# Markdown Showcase

A demonstration of Markdown formatting and rendering.

## 1. Text Formatting

**Bold text**

_Italic text_

~~Strikethrough text~~

`Inline code`

> This is a blockquote.

---

## 2. Mathematical Equations

Inline mathematics:

The famous equation is $E = mc^2$.

Block mathematics:

$$
E = mc^2
$$

Quadratic formula:

$$
x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}
$$

Summation:

$$
\sum_{i=1}^{n} i = \frac{n(n+1)}{2}
$$

Integral:

$$
\int_0^\infty e^{-x} dx = 1
$$

Matrix:

$$
A =
\begin{bmatrix}
1 & 2 & 3 \
4 & 5 & 6 \
7 & 8 & 9
\end{bmatrix}
$$

---

## 3. Syntax-Highlighted Code

### Python

```python
def fibonacci(n):
    a, b = 0, 1

    for _ in range(n):
        print(a)
        a, b = b, a + b

fibonacci(10)
```

### Java

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello World!");
    }
}
```

### JavaScript

```javascript
const greet = (name) => {
  console.log(`Hello, ${name}!`);
};

greet("ChatGPT");
```

### Kotlin

```kotlin
fun main() {
    val message = "Hello Android!"
    println(message)
}
```

### SQL

```sql
SELECT name, email
FROM users
WHERE active = true
ORDER BY name ASC;
```

---

## 4. Images

### Remote Image

![Mountain Landscape](https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=1000)

### Image with Link

[![Example Image](https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=500)](https://unsplash.com/)

---

## 5. Tables

| Language   | Type            | Popularity |
| ---------- | --------------- | ---------- |
| Python     | General-purpose | High       |
| Kotlin     | Android         | High       |
| JavaScript | Web             | High       |
| Rust       | Systems         | Growing    |

---

## 6. Lists

### Unordered List

- Android
- iOS
- Web
  - React
  - Angular
  - Vue

### Ordered List

1. Install dependencies.
2. Configure the project.
3. Build the application.
4. Run tests.

### Task List

- [x] Create project
- [x] Configure Gradle
- [ ] Implement UI
- [ ] Write tests

---

## 7. Links

[Google](https://www.google.com)

[GitHub](https://github.com)

[Markdown Guide](https://www.markdownguide.org/)

---

## 8. HTML Inside Markdown

<details>
<summary>Click to expand</summary>

This is expandable content using HTML.

</details>

---

## 9. Mathematical Calculation Example

Given:

$$
a = 5,\quad b = 10
$$

Calculate:

$$
c = a^2 + b^2
$$

Therefore:

$$
c = 25 + 100 = 125
$$

---

## 10. Conclusion

Markdown supports:

- Rich text formatting
- Mathematical equations using LaTeX
- Syntax-highlighted code blocks
- Images and hyperlinks
- Tables and lists
- Embedded HTML (platform-dependent)
