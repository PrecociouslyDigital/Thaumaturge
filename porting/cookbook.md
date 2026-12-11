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
