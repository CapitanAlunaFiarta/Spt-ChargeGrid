# ChargeGrid · DESIGN.md

Direcție: tehnic și calm, cu o notă premium. Bleumarin închis pentru suprafețele mari, auriu ca accent de brand,
verde doar pentru stare. Tokenii sunt în `api-gateway/src/main/resources/static/assets/site.css`; paginile folosesc
numai variabilele, niciodată valori brute.

## Culori

| Token | Light | Dark | Rol |
| --- | --- | --- | --- |
| `--bg` | `#F7F5F0` | `#0B1621` | fundalul paginii (hârtie caldă / noapte) |
| `--surface` | `#FFFFFF` | `#112233` | carduri, formulare, tabele |
| `--ink` | `#0F1F2E` | `#EAF0F5` | text principal |
| `--muted` | `#4A5868` | `#A3B3C2` | text secundar, etichete |
| `--line` | `#E3DED3` | `#22384D` | borduri, separatori |
| `--navy` | `#0F1F2E` | `#0F1F2E` | antet, hero, secțiuni întunecate (în ambele moduri) |
| `--gold` | `#D9AE4E` | `#E6BE5F` | accent de brand: butonul principal (text bleumarin), numerotare, detalii pe fundal închis |
| `--gold-ink` | `#8A6416` | `#E6BE5F` | auriu pentru text și linkuri pe fundal deschis |
| `--gold-soft` | `#F4E7C6` | `#3A2F14` | fundal discret pentru evidențieri |
| `--green` | `#10B981` | `#34D399` | doar stare: „disponibil”, succes |
| `--green-ink` | `#047857` | `#34D399` | text de succes |
| `--warn` / `--danger` | `#92400E` / `#B42318` | `#FBBF24` / `#F87171` | rezervat, erori, anulare |

Contrast verificat (WCAG): text principal 15:1, text secundar ≥ 6.7:1, auriu pe alb 5.4:1, bleumarin pe auriu 8:1.
Auriul deschis (`--gold`) nu se folosește niciodată ca text pe fundal deschis.

## Tipografie

- Titluri: **Space Grotesk** 600/700, cu rezervă `system-ui`.
- Text: **Inter** 400/500/600, cu rezervă `system-ui, Segoe UI, Roboto`.
- Scară (rem): 0.8125 etichete · 0.875 mic · 1 text (16px) · 1.125 lead · 1.5 h3 · 2 h2 · 2.75–3.5 h1 (fluid cu `clamp`).
- Înălțimea rândului: 1.6 pentru text, 1.15 pentru titluri. Paragrafele au maxim 65 de caractere.

## Spațiere și layout

- Scară de 4px: 4, 8, 12, 16, 24, 32, 48, 64, 96 (`--s1`…`--s9`).
- Secțiuni: 96px vertical pe desktop, 64px pe telefon. Lățimea conținutului: 1120px.

## Formă și adâncime

- Rază: 8px pentru controale, 14px pentru carduri, 999px pentru etichete de stare.
- O singură umbră (`--shadow`) pentru carduri ridicate; restul are doar bordură.

## Componente

- **Buton principal:** auriu, text bleumarin, 600. Hover mai închis, focus cu inel de 3px (`--focus`), disabled la 50% opacitate.
- **Buton secundar:** contur `--line`, text `--ink`. Pe fundal închis: contur alb la 30% opacitate.
- **Link:** `--gold-ink`, subliniat la hover.
- **Câmp:** fundal `--surface`, bordură `--line`, focus cu inel.
- **Etichetă de stare:** AVAILABLE/PAID/CONFIRMED verde, RESERVED/ACTIVE/UNPAID chihlimbar, CHARGING albastru, OUT_OF_SERVICE/CANCELLED roșu.
- **Antet:** bleumarin, logo cu „Grid” auriu.
- **Subsol:** bleumarin, text secundar deschis.

## Imagini și iconițe

Fără poze de stoc. Ilustrațiile sunt interfața însăși (machete construite din componentele reale) și diagrame
simple. Iconițele sunt SVG inline cu linie de 1.75px; fără emoji.
