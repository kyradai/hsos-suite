//! Platform-independent foundations shared by HSOS applications.

#[derive(Debug, Clone, PartialEq, Eq, Hash)]
pub struct AppId(String);

impl AppId {
    pub fn parse(value: impl Into<String>) -> Result<Self, AppIdError> {
        let value = value.into();
        let valid = !value.is_empty()
            && value.len() <= 64
            && value
                .bytes()
                .all(|b| b.is_ascii_lowercase() || b.is_ascii_digit() || b == b'-');

        if valid {
            Ok(Self(value))
        } else {
            Err(AppIdError)
        }
    }

    pub fn as_str(&self) -> &str {
        &self.0
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct AppIdError;

impl std::fmt::Display for AppIdError {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.write_str(
            "application ID must contain 1-64 lowercase ASCII letters, digits, or hyphens",
        )
    }
}

impl std::error::Error for AppIdError {}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn accepts_valid_ids() {
        let id = AppId::parse("writer-2").expect("valid ID");
        assert_eq!(id.as_str(), "writer-2");
    }

    #[test]
    fn rejects_empty_or_unsafe_ids() {
        assert!(AppId::parse("").is_err());
        assert!(AppId::parse("../store").is_err());
        assert!(AppId::parse("Writer").is_err());
        assert!(AppId::parse("has space").is_err());
    }
}
