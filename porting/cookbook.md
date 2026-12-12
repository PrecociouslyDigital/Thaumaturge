# Cookbook

Each entry shows one fix that agents apply by hand. The `Matches:` line is a regular expression over `message | symbol` of a compiler error. burndown.sh copies an entry into a task file when one of the batch's errors matches it.

## block-access: Block methods that 1.21 made protected

Matches: `attempting to assign weaker access privileges; was public`

1.20.1 declares these methods public. Make the override public and change nothing else.

Before:
```java
@Override
protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
```
After:
```java
@Override
public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
```

## block-codec: Blocks have no codec in 1.20.1

Matches: `simpleCodec|propertiesCodec|does not override or implement a method from a supertype`

Only for a `codec()` method that returns a `MapCodec`. 1.20.1 blocks have no codec. Delete the `codec()` override and the `CODEC` field it returns. Keep the field if other code in the file uses `CODEC` for something else. Remove the `MapCodec` import when nothing else uses it.

Before:
```java
public final class BlockTaintSoil extends Block {
    public static final MapCodec<BlockTaintSoil> CODEC = simpleCodec(BlockTaintSoil::new);

    public BlockTaintSoil(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<BlockTaintSoil> codec() {
        return CODEC;
    }
}
```
After:
```java
public final class BlockTaintSoil extends Block {
    public BlockTaintSoil(Properties properties) {
        super(properties);
    }
}
```

## player-will-destroy: playerWillDestroy returns void

Matches: `return type BlockState is not compatible with void|void cannot be converted to BlockState`

In 1.20.1 `playerWillDestroy` returns `void`. Keep the body. Call `super.playerWillDestroy(...)` as a statement and drop the returned state.

Before:
```java
@Override
public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    spill(level, pos);
    return super.playerWillDestroy(level, pos, state, player);
}
```
After:
```java
@Override
public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    spill(level, pos);
    super.playerWillDestroy(level, pos, state, player);
}
```

## holder-as-supplier: A DeferredHolder is a Supplier of its registry type

Matches: `DeferredHolder<.*> cannot be converted to Supplier<|DeferredItem<.*> cannot be converted to Supplier<|DeferredBlock<.*> cannot be converted to Supplier<`

On Forge a `Holder<R>` is a `Supplier<R>`, so `DeferredHolder<R, T>` supplies `R`, not `T`. Pass a method reference where a `Supplier<T>` is expected.

Before:
```java
EssentiaAccess.bind(TTDataComponents.ASPECT_FILTER);
```
After:
```java
EssentiaAccess.bind(TTDataComponents.ASPECT_FILTER::get);
```

## vanilla-components: Vanilla data components have 1.20.1 methods

Matches: `variable DataComponents|package net.minecraft.core.component does not exist|class PotionContents|class DataComponentPatch|class DataComponentMap`

The mod's own components (`TTDataComponents`) already work through `Components`. Vanilla's `DataComponents` do not exist in 1.20.1. Use the stack method that 1.20.1 has for each one.

| 1.21 | 1.20.1 |
|---|---|
| `stack.get(DataComponents.DAMAGE)` | `stack.getDamageValue()` |
| `stack.set(DataComponents.DAMAGE, n)` | `stack.setDamageValue(n)` |
| `stack.has(DataComponents.CUSTOM_NAME)` | `stack.hasCustomHoverName()` |
| `stack.get(DataComponents.CUSTOM_NAME)` | `stack.hasCustomHoverName() ? stack.getHoverName() : null` |
| `stack.set(DataComponents.CUSTOM_NAME, name)` | `stack.setHoverName(name)` |
| `stack.get(DataComponents.POTION_CONTENTS)` then `.potion()` | `PotionUtils.getPotion(stack)` |
| `PotionContents.getAllEffects()` or `.customEffects()` | `PotionUtils.getMobEffects(stack)` |
| `PotionContents.getColor()` | `PotionUtils.getColor(stack)` |
| `stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion))` | `PotionUtils.setPotion(stack, potion.value())` |
| `stack.get(DataComponents.RARITY)` | `stack.getRarity()` |
| `stack.get(DataComponents.STORED_ENCHANTMENTS)` | `EnchantedBookItem.getEnchantments(stack)` |
| `stack.get(DataComponents.BLOCK_ENTITY_DATA)` | `BlockItem.getBlockEntityData(stack)` |

For any other vanilla component, look up the 1.20.1 `ItemStack` API with the api tool.


## gui-layer: GUI layers become Forge overlays

Matches: `LayeredDraw|class Layer|class DeltaTracker|variable VanillaGuiLayers`

A 1.21 `LayeredDraw.Layer` becomes a Forge `IGuiOverlay`. `render` takes the Forge GUI, the graphics, the partial tick and the screen size. Use the `partialTick` argument where the code read the `DeltaTracker`.

Before:
```java
public final class RadialFocusOverlay implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        renderRadialHud(graphics, mc, deltaTracker.getGameTimeDeltaPartialTick(false), time);
```
After:
```java
public final class RadialFocusOverlay implements IGuiOverlay {
    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        renderRadialHud(graphics, mc, partialTick, time);
```

## mapcodec-type: Some 1.20.1 types take a Codec where 1.21 takes a MapCodec

Matches: `cannot infer type-variable\(s\) I|MapCodec<.*> cannot be converted to Codec<`

StructureType, PlacementModifierType, StructureProcessorType, TrunkPlacerType and FoliagePlacerType return a `Codec` in 1.20.1. Mod codecs are `MapCodec`s. Call `.codec()` on them. Change nothing else.

Before:
```java
STRUCTURE_TYPES.register("mound", () -> () -> MoundStructure.CODEC);
```
After:
```java
STRUCTURE_TYPES.register("mound", () -> () -> MoundStructure.CODEC.codec());
```
