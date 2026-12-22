# Paper Stasis Fixer for 26.3

A Paper plugin that makes wireless (fishing rod) stasis chambers work on Paper 26.3 servers.

When your bobber lands on a pressure plate, the plugin puts an invisible armor stand there, so the plate stays pressed after you walk away or log off. Use your rod again, from anywhere, and the plate is released: the trapdoor closes and your ender pearl brings you back.

This is an unofficial rewrite of [Paper Stasis Fixer](https://modrinth.com/plugin/paper-stasis-fixer) 1.0.2 by **Trixxerr**. It is not the official repo.

## Install

1. Download `Paper-Stasis-Fixer-1.0.2-26.3.jar`.
2. Put it in the `plugins` folder of your Paper 26.3 server.
3. Remove the old `Paper-Stasis-Fixer` jar. Both use the same plugin name, so only one can be loaded.
4. Restart the server.

Your saved `holders.yml` keeps working. Servers older than 26.3 will not load this version.

## How to use

1. Cast your fishing rod onto the pressure plate of your stasis chamber.
2. Throw an ender pearl into the chamber.
3. Go wherever you want.
4. Use your fishing rod to get back.

Each player can have one rod connected at a time.

## What changed from 1.0.2

- Made for Paper 26.3.
- The armor stand is found and removed even after its chunk was unloaded, you logged off or the server restarted. Before, it could be lost and the plate stayed pressed.
- Reeling in a bobber that lies on the plate now releases the plate.
- Catching a fish or an entity also removes the stand.

## Good to know

A stand also appears where you last used the rod. If the pearl teleports you away from there, that stand stays until your next cast, which removes it.

## Tested

On Paper 26.3 build 277, using the rod from far away, after logging off and back on, from the Nether, and after a server restart.

## Source

The code is in `src`. Compile it against the Paper 26.3 API with Java 25.

## License

MIT, like the original. See `LICENSE`.
