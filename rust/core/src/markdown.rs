use pulldown_cmark::{html, Parser, Options};
use ammonia::clean;

#[uniffi::export]
pub fn markdown_to_html(markdown: String) -> String {
    let mut options = Options::empty();
    options.insert(Options::ENABLE_TABLES);
    options.insert(Options::ENABLE_TASKLISTS);
    options.insert(Options::ENABLE_STRIKETHROUGH);
    options.insert(Options::ENABLE_FOOTNOTES);

    let parser = Parser::new_ext(&markdown, options);
    let mut html_output = String::new();
    html::push_html(&mut html_output, parser);

    // Sanitize with ammonia
    let sanitized = clean(&html_output);
    sanitized
}
