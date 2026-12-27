use std::fmt;

#[derive(Debug, uniffi::Error)]
pub enum CoreError {
    HelloFailed,
}

impl fmt::Display for CoreError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            CoreError::HelloFailed => write!(f, "hello failed"),
        }
    }
}

uniffi::setup_scaffolding!();

mod pdf;
pub use pdf::*;

#[uniffi::export]
fn hello() -> Result<String, CoreError> {
    Ok("Hello from Rust".to_string())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn hello_returns_greeting() {
        let result = hello().expect("hello should not fail");
        assert_eq!(result, "Hello from Rust");
    }
}
