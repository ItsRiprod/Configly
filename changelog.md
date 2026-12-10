# v1.3.0

Configly now uses [Embedly](https://github.com/itsriprod/embedly) to coordinate its copies.

- When several mods bundle different versions of Configly, the **newest** copy now creates the config store. Before, it was whichever copy happened to load first. (A 1.2.x copy that sets up first still registers it.)
- Nothing changes for mods that use Configly: `Configly.register`, `get`, `getOrElse` and `install` work exactly as before, and no new calls are needed.
- Works alongside mods that still bundle Configly 1.2.x or older.
- Added `Configly.describe()`, which reports the version in use and every copy on the server. Useful in bug reports.
- **Don't relocate Configly** when you shade it. Unrelocated copies in different mods stay separate on Hytale, and the copies find each other by class name, so a relocated copy would set up a second store.
- The Maven artifact is the same jar as on mod sites. When you shade it, your mod's own `manifest.json` takes precedence over Configly's.
- Updated to Hytale Update 8.

# v1.2.0

Updated to Update 7

# v1.1.0

Updated to Update 6

# v1.0.2

Updated configly to correctly be MIT

Updated configly to support Update 6
Note: it will continue to error until update 6 fully releases due to semver issues


# v1.0.1
Updated to use CI/CD publishing

# v1.0.0

Initial release.

- Shared `Server/Configs/` asset store, registered once per JVM regardless of how many mods bundle Configly.
- Per-mod config types declared with `Configly.register(type, class, codec)`.
- `ConfigRef` typed accessor with reload-aware caching.
- `.patch` support on configs via Patchly.
- Configs visible in the asset editor.
