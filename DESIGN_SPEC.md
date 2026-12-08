# DORA-MENU — UI specification

## Locked direction

- Visual universe: Hybrid — cute sky world outside, futuristic gadget lab inside.
- Character presence: a pocket companion appears in the setup, full-screen meal card and launcher widget.
- Information architecture: one meal only — current serving meal, otherwise next upcoming meal.
- Data: VIT Vellore public MessIT JSON, with a one-time hostel/mess selection.

## Brand system

| Token | Value | Use |
|---|---|---|
| Deep space | `#041A3A` | App background |
| Gadget navy | `#082B5E` | Widget and menu card |
| Portal blue | `#168BDB` | Primary surfaces |
| Holo cyan | `#71E8FF` | Borders, highlights, live state |
| Gadget gold | `#FFD85D` | Important status and accents |
| Cloud white | `#EAF8FF` | Primary text |
| Signal green | `#8CFFB8` | NOW SERVING state |

## Full-screen flow

1. Setup: choose hostel and mess once.
2. Main scene: DORA-MENU header, campus status, rotating portal rings, one oversized 4D-pocket meal card.
3. Main card: meal name, date, serving/up-next state, all available menu items, timing window.
4. Footer: MessIT source attribution, last sync state, manual Sync action, settings.

There is no bottom navigation because this is a single-purpose utility.

## Home-screen widget

- Medium-first widget, target 4×2 cells.
- Brand and campus line across the top.
- Meal status, meal name, concise menu preview and time window.
- Pocket-companion art on the right.
- Whole widget opens the app; no tiny, unreliable tap targets.
- Updates use local cached data; the widget does not perform a network request during layout.

## Motion language

- Slow orbit around the portal in the full-screen app.
- Small sparkles and floating cloud shapes in the backdrop.
- No continuous widget animation; the Android launcher surface must remain efficient.
- Status transitions happen as the local time passes the published meal windows.

## Empty and offline states

- First run: "Pocket not configured" / open app to choose the mess.
- No published entry: "No menu in the time machine" — never fabricate the meal.
- Network unavailable with cache: display saved menu and a visible offline label.
- No network and no cache: clear retry state.
