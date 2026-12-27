# Version splits

One source tree, three jars (26.1/26.2, 26.3 and 26.4). Add new finds here.

## 26.3 is a separate jar

`./gradlew build` produces `booksmart-X.Y.Z+26.1.jar` (26.1.x and 26.2). `./gradlew build -PmcTarget=26.3`
produces `booksmart-X.Y.Z+26.3.jar` (pins in `gradle-26.3.properties`). Files under `src/mc26_3/java` and
`src/mc26_3/resources` replace the same-named file of `src/main`; `src/mc26_3/remove.txt` lists main
files the 26.3 jar drops. `verifyMixinClasses` (part of `check`) fails when a mixins.json entry has no
class in that variant. Check each jar against the Minecraft versions it claims without starting the game:
`python <minecraft-mods skill>/scripts/linkcheck.py <jar> <mapped minecraft jar>`
(plugin-gated twins report as missing on the other version; that is expected).

| What | 26.1/26.2 | 26.3 | Fix |
|---|---|---|---|
| Left mouse button | 0 | 1 (`InputConstants.MOUSE_BUTTON_LEFT`) | `MouseButtons.isLeft`, replaced in `src/mc26_3` |

Full 26.3 table: kept with the `minecraft-mods` skill.

## 26.4 is a separate jar

`./gradlew build -PmcTarget=26.4` produces `booksmart-X.Y.Z+26.4.jar` (pins in `gradle-26.4.properties`, `minecraft >=26.4`, Fabric
Loader 0.20 or later). The layers stack: `src/mc26_4` over `src/mc26_3` over `src/main`, and the last same-named file wins.

| What | Up to 26.3 | 26.4 | Fix |
|---|---|---|---|
| Recipe book | origin `getXOrigin()`, `getYOrigin()`; drawn from `extractRenderState` | an `AbstractContainerWidget`: `getX()`, `getY()`, `extractWidgetRenderState(graphics)`, called only while visible | `RecipeBookStickyMixin` in `src/mc26_4` |
| Placing a recipe | `tryPlaceRecipe` returns whether it was placed | returns nothing | inject after `handlePlaceRecipe`, which only runs for a placement |
| Recipe button | `RecipeButton.init` | `RecipeButton.update` | `RecipeButtonStickyMixin` in `src/mc26_4` |
