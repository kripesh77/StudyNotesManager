use pdfium_render::prelude::*;
use std::fmt;
use std::sync::OnceLock;

static PDFIUM: OnceLock<Pdfium> = OnceLock::new();

fn get_pdfium() -> Result<&'static Pdfium, PdfError> {
    if let Some(p) = PDFIUM.get() {
        return Ok(p);
    }
    let bindings = Pdfium::bind_to_system_library().map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    let pdfium = Pdfium::new(bindings);
    // Ignore error if already initialized by another thread
    let _ = PDFIUM.set(pdfium);
    PDFIUM.get().ok_or_else(|| PdfError::LoadFailed { msg: "Failed to init Pdfium".to_string() })
}

#[derive(Debug, uniffi::Error)]
pub enum PdfError {
    LoadFailed { msg: String },
    RenderFailed { msg: String },
}

impl fmt::Display for PdfError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            PdfError::LoadFailed { msg } => write!(f, "Load failed: {}", msg),
            PdfError::RenderFailed { msg } => write!(f, "Render failed: {}", msg),
        }
    }
}

#[derive(uniffi::Record)]
pub struct RenderedPage {
    pub width: u32,
    pub height: u32,
    pub rgba: Vec<u8>,
    pub page_count: u32,
}

#[uniffi::export]
pub fn render_pdf_page(pdf_bytes: Vec<u8>, page_index: u32, scale: f32) -> Result<RenderedPage, PdfError> {
    let pdfium = get_pdfium()?;
    let document = pdfium.load_pdf_from_byte_slice(&pdf_bytes, None).map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    let page_count = document.pages().len() as u32;
    let page = document.pages().get(page_index as i32).map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    let page_width = page.width().value as f32;
    let page_height = page.height().value as f32;
    let width = (page_width * scale) as u32;
    let height = (page_height * scale) as u32;
    let bitmap = page.render(width as i32, height as i32, None).map_err(|e| PdfError::RenderFailed { msg: e.to_string() })?;
    let rgba = bitmap.as_rgba_bytes();
    Ok(RenderedPage {
        width,
        height,
        rgba,
        page_count,
    })
}

#[uniffi::export]
pub fn get_page_aspect_ratio(pdf_bytes: Vec<u8>, page_index: u32) -> Result<f32, PdfError> {
    let pdfium = get_pdfium()?;
    let document = pdfium.load_pdf_from_byte_slice(&pdf_bytes, None).map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    let page = document.pages().get(page_index as i32).map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    let w = page.width().value as f32;
    let h = page.height().value as f32;
    Ok(w / h)
}

#[uniffi::export]
pub fn get_page_count(pdf_bytes: Vec<u8>) -> Result<u32, PdfError> {
    let pdfium = get_pdfium()?;
    let document = pdfium.load_pdf_from_byte_slice(&pdf_bytes, None).map_err(|e| PdfError::LoadFailed { msg: e.to_string() })?;
    Ok(document.pages().len() as u32)
}
