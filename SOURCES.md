# Data-source references

- MessIT website: https://messit.vinnovateit.com/
- MessIT public web source: https://github.com/VinnovateIT/messit-web
- Public JSON example (Men's Hostel, Special Mess): https://messit.vinnovateit.com/menu-data/hostel-1-mess-1.json
- Android Glance overview: https://developer.android.com/develop/ui/compose/glance
- Glance 1.2.0 release notes: https://developer.android.com/jetpack/androidx/releases/glance

The VIT source mapping and timings were checked against the public MessIT frontend and its public static JSON feed on 8 December 2026. The source may change its data paths or meal timings later; keep the feed URL and time windows isolated in `MenuRepository.kt` and `NextMealResolver.kt`.
