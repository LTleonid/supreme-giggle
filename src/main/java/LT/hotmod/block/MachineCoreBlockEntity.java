package LT.hotmod.block;

import LT.hotmod.multiblock.MultiblockStructure;
import LT.hotmod.multiblock.Structures;
import LT.hotmod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

/**
 * Хранит «собрана ли структура», какая именно и как повёрнута.
 * Поворот и структура — те же, по которым шла проверка при сборке, поэтому
 * наложенная модель и порты (см. {@link #getPorts()}) всегда совпадают с реальными блоками.
 */
public class MachineCoreBlockEntity extends BlockEntity implements MenuProvider {
    // Ресурсы ядра: энергия, жидкость и «крио» (хладагент) — текущее и максимальное значение. Сейчас только показываются в GUI.
    private int energy, maxEnergy = 50000;
    private int fluid, maxFluid = 20000;
    private int cryo, maxCryo = 10000;

    // Данные для GUI (синхронизируются с клиентом): 0-1 энергия, 2-3 жидкость, 4-5 крио, 6 тип структуры (1..4), 7 собрана ли.
    private final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> energy;
                case 1 -> maxEnergy;
                case 2 -> fluid;
                case 3 -> maxFluid;
                case 4 -> cryo;
                case 5 -> maxCryo;
                case 6 -> switch (structureId) {
                    case "cryo_mixer" -> 1;
                    case "pump_station" -> 2;
                    case "cooling_station" -> 3;
                    case "steam_turbine" -> 4;
                    default -> 0;
                };
                case 7 -> formed ? 1 : 0;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 8; }
    };

    // Состояние сборки: собрана ли структура и какая именно (id). Сохраняется в мир.
    private boolean formed = false;
    private String structureId = "";
    /** Сколько раз структура повёрнута по часовой стрелке (0..3) относительно схемы. */
    private int turns = 0;
    /** Где рисовать модель относительно этого блока: в половинках блока по X/Z и в блоках по Y. */
    private int offsetX2 = 0;
    private int offsetY = 0;
    private int offsetZ2 = 0;

    public MachineCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE_CORE, pos, state);
    }

    // Числовой код структуры для GUI: 1 мешалка, 2 насосная, 3 охлаждающая, 4 турбина.
    public int structureKind() {
        return switch (structureId) {
            case "cryo_mixer" -> 1;
            case "pump_station" -> 2;
            case "cooling_station" -> 3;
            case "steam_turbine" -> 4;
            default -> 0;
        };
    }

    // Заголовок GUI: перевод по ключу multiblock.hotmod.<id>.
    @Override
    public Component getDisplayName() {
        String id = structureId == null || structureId.isEmpty() ? "unknown" : structureId;
        return Component.translatable("multiblock.hotmod." + id);
    }

    // Создаёт меню (GUI) для игрока, открывшего ядро.
    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new LT.hotmod.machine.MultiblockMenu(syncId, inv, data);
    }

    // Геттеры состояния собранной структуры (используются рендером, молотком и обработчиком поломки).
    public boolean isFormed() {
        return formed;
    }

    public String getStructureId() {
        return structureId;
    }

    public int getTurns() {
        return turns;
    }

    public int getOffsetX2() {
        return offsetX2;
    }

    public int getOffsetY() {
        return offsetY;
    }

    public int getOffsetZ2() {
        return offsetZ2;
    }

    /** Порты готовой конструкции (тип + позиция в мире), считаются по той же схеме и повороту. */
    public List<MultiblockStructure.Port> getPorts() {
        MultiblockStructure structure = Structures.byId(structureId);
        if (!formed || structure == null) {
            return List.of();
        }
        return structure.ports(worldPosition, turns);
    }

    // «Собрать»: запоминаем структуру и поворот, заменяем остальные блоки схемы невидимыми HiddenPart
    // (с запоминанием исходного вида), а якорь помечаем FORMED=true — после этого рисуется наложенная модель.
    public void form(MultiblockStructure structure, int turns) {
        int[] offset = structure.modelOffset(turns);
        this.formed = true;
        this.structureId = structure.id();
        this.turns = turns & 3;
        this.offsetX2 = offset[0];
        this.offsetY = offset[1];
        this.offsetZ2 = offset[2];
        // Keep the anchor and its block entity; only replace the other cells.
        for (var cell : structure.cells()) {
            var at = structure.worldPos(worldPosition, cell, turns);
            if (!at.equals(worldPosition)) {
                level.setBlock(at, HiddenPartBlock.hidden(cell.symbol()), Block.UPDATE_CLIENTS);
            }
        }
        BlockState formedState = getBlockState().setValue(MachineCoreBlock.FORMED, true);
        level.setBlock(worldPosition, formedState, Block.UPDATE_ALL);
        setChanged();
        level.sendBlockUpdated(worldPosition, formedState, formedState, Block.UPDATE_ALL);
    }

    // «Разобрать»: возвращаем видимые исходные блоки вместо невидимых и снимаем FORMED.
    // Меняем только те блоки, которые всё ещё являются скрытыми частями именно этой структуры.
    public void unform() {
        MultiblockStructure structure = Structures.byId(structureId);
        this.formed = false;
        if (level != null && structure != null) {
            for (var cell : structure.cells()) {
                var at = structure.worldPos(worldPosition, cell, turns);
                if (level.hasChunkAt(at)) {
                    var current = level.getBlockState(at);
                    if (current.is(LT.hotmod.registry.ModBlocks.HIDDEN_PART)
                            && current.equals(HiddenPartBlock.hidden(cell.symbol()))) {
                        level.setBlock(at, HiddenPartBlock.original(current), Block.UPDATE_CLIENTS);
                    }
                }
            }
            var state = level.getBlockState(worldPosition);
            if (state.is(LT.hotmod.registry.ModBlocks.MACHINE_CORE)) {
                level.setBlock(worldPosition, state.setValue(MachineCoreBlock.FORMED, false), Block.UPDATE_CLIENTS);
            }
        }
        setChanged();
    }

    /** Раз в секунду проверяем, что структура всё ещё цела; иначе наложение пропадает. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineCoreBlockEntity be) {
        if (!be.formed || level.getGameTime() % 20L != 0L) {
            return;
        }
        MultiblockStructure structure = Structures.byId(be.structureId);
        if (structure == null || !structure.checkAt(level, pos, be.turns, true)) {
            be.unform();
        }
    }

    // Сохранение в мир: собрана ли, id структуры, поворот и смещение модели.
    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putBoolean("formed", formed);
        output.putString("structure", structureId);
        output.putInt("turns", turns);
        output.putInt("ox2", offsetX2);
        output.putInt("oy", offsetY);
        output.putInt("oz2", offsetZ2);
        super.saveAdditional(output);
    }

    // Загрузка из мира (значения по умолчанию, если поля нет).
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        formed = input.getBooleanOr("formed", false);
        structureId = input.getStringOr("structure", "");
        turns = input.getIntOr("turns", 0);
        offsetX2 = input.getIntOr("ox2", 0);
        offsetY = input.getIntOr("oy", 0);
        offsetZ2 = input.getIntOr("oz2", 0);
    }

    // Что отправлять клиенту при загрузке чанка: тот же набор данных, что и при сохранении (нужен рендеру модели).
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }

    // Пакет синхронизации блок-сущности с клиентом.
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // Помимо пометки «изменено» сразу уведомляем клиентов, чтобы наложенная модель обновилась.
    @Override
    public void setChanged() {
        super.setChanged();
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }
}
