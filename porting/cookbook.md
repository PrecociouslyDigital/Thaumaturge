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

## vanilla-components: Vanilla data components without a shim

Matches: `variable TOOL|variable FOOD|variable RARITY|variable TRIM|variable BLOCK_ENTITY_DATA|variable ATTRIBUTE_MODIFIERS|variable ENCHANTMENT_GLINT_OVERRIDE|class Tool|package net.minecraft.world.item.component does not exist`

`Components` already handles the mod's components and vanilla `DAMAGE`, `CUSTOM_NAME`, `POTION_CONTENTS` and `STORED_ENCHANTMENTS`. Do not change those calls. The vanilla components below have no shim. Use the 1.20.1 method instead.

| 1.21 | 1.20.1 |
|---|---|
| `Components.get(stack, DataComponents.FOOD) != null` | `stack.isEdible()` |
| `Components.get(stack, DataComponents.RARITY)` | `stack.getRarity()` |
| `Components.get(stack, DataComponents.TRIM)` | `ArmorTrim.getTrim(level.registryAccess(), stack)`, an Optional |
| `Components.get(stack, DataComponents.BLOCK_ENTITY_DATA)` | `BlockItem.getBlockEntityData(stack)`, a CompoundTag or null |
| `Components.get(stack, DataComponents.ATTRIBUTE_MODIFIERS)` | `stack.getAttributeModifiers(slot)` for each slot |
| a `Tool` rule that a block is mineable with a pickaxe | `stack.canPerformAction(ToolActions.PICKAXE_DIG)` |
| `tool.getMiningSpeed(state)` | `stack.getDestroySpeed(state)` |

## entity-api: Entity methods that 1.20.1 names differently

Matches: `method igniteForSeconds|method getDefaultGravity|variable UNDEAD|method getKnownMovement|class Arrow|method dropCustomDeathLoot`

| 1.21 | 1.20.1 |
|---|---|
| `entity.igniteForSeconds(s)` | `entity.setSecondsOnFire((int) s)` |
| `entity.getType().is(EntityTypeTags.UNDEAD)` | `entity.getMobType() == MobType.UNDEAD` (entity must be a LivingEntity) |
| `target.getKnownMovement()` | `target.getDeltaMovement()` |
| `new Arrow(level, owner, arrowStack, weapon)` | `new Arrow(level, owner)` then `arrow.setEffectsFromItem(arrowStack)` |
| `dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean hit)` | `dropCustomDeathLoot(DamageSource source, int looting, boolean hit)` |
| `protected double getDefaultGravity()` on a projectile | `protected float getGravity()` |
| `new ClipContext(from, to, block, fluid, collisionContext)` | `new ClipContext(from, to, block, fluid, entity)`, passing the entity the context was made for |

Keep any value the 1.21 code passes. Never pass null where 1.21 passed a real entity or context.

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
