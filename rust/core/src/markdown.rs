use pulldown_cmark::{html, Parser, Options};
use ammonia::clean;

#[uniffi::export]
pub fn markdown_to_html(markdown: String, dark_mode: bool) -> String {
    let mut options = Options::empty();
    options.insert(Options::ENABLE_TABLES);
    options.insert(Options::ENABLE_TASKLISTS);
    options.insert(Options::ENABLE_STRIKETHROUGH);
    options.insert(Options::ENABLE_FOOTNOTES);
    options.insert(Options::ENABLE_MATH);

    let parser = Parser::new_ext(&markdown, options);
    let mut html_output = String::new();
    html::push_html(&mut html_output, parser);

    let sanitized = clean(&html_output);

    let dark_class = if dark_mode { "dark" } else { "" };

    format!(
        r#"<div class="{}">{}</div>"#,
        dark_class, sanitized
    )
}
