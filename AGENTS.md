# hana-terrazzo: notes for agents

This is the Android app of Hana Terrazzo. **It also has a website and an iOS version. When you change something here, do not forget to make the same change there.**

| Folder | What it is | Repo |
|---|---|---|
| `../hana-terrazzo-web` | website (hana.situs.id), the products, pictures and 3D models | https://github.com/hifebriansyah/hana-terrazzo-web |
| `../hana-terrazzo-android` | Android app (Kotlin, Jetpack Compose) | https://github.com/hifebriansyah/hana-terrazzo-android |
| `../hana-terrazzo-ios` | iOS app (Swift, SwiftUI) | https://github.com/hifebriansyah/hana-terrazzo-ios |

- Products are data: `data/items.json` in the website project is the only copy, and the apps read it from the live site. Do not rename or remove a field, old apps still need it.
- Keep the same in all three by hand: the texts around the products, the WhatsApp number, the shop's address and the colours.
- If you cannot change or test another version now, tell the user which one is behind and what is missing.
- Each project is its own git repo: commit in each one, and keep each `README.md` current.
