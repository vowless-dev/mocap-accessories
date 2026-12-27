# Mocap Plus - Accessories

Makes items in [Accessories](https://modrinth.com/mod/accessories) slots show up in mocap recordings, also cosmetic and hidden ones. Actors put them on and take them off like the recorded player, but the items have no effects.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Accessories and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

## Building

Put the Mocap Plus, Accessories and owo-lib jars in `libs/fabric` and `libs/neoforge`, the libraries from inside of owo-lib in `libs/nested` and run `gradlew build`. `gradlew runClientGameTest` and `gradlew :neoforge:runClient -PclientTest` test it in the game. Each Minecraft version is on its own branch.
