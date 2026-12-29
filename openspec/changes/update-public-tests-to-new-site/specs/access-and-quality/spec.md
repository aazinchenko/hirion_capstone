## MODIFIED Requirements

### Requirement: QA-4 Home page has SEO basics
The home page `/` SHALL have the document title "Hirion, The Swiss job market under one roof",
a meta description "One platform helping candidates navigate their careers and companies discover their next
great hire. AI job matching for Switzerland.", a canonical link `https://hirion.ch/`, exactly one heading level 1,
and the site SHALL serve `/robots.txt` and `/sitemap.xml` with HTTP status 200; `/robots.txt` SHALL
disallow the private areas `/dashboard` and `/settings`.

#### Scenario: Home page metadata
- **WHEN** a guest opens `/`
- **THEN** the document title is "Hirion, The Swiss job market under one roof", the `meta[name="description"]`
  content is "One platform helping candidates navigate their careers and companies discover their next great hire.
  AI job matching for Switzerland.", the `link[rel="canonical"]` href is `https://hirion.ch/` and there is exactly
  one heading level 1

#### Scenario: robots.txt and sitemap.xml
- **WHEN** a client requests `/robots.txt` and `/sitemap.xml`
- **THEN** both responses have HTTP status 200 and `/robots.txt` contains the lines
  "Disallow: /dashboard" and "Disallow: /settings"
