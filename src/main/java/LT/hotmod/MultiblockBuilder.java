package LT.hotmod;



import jogamp.common.util.SyncedBitfield;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.system.ffm.mapping.Mapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// Класс для описания мультиблочки, послойно ( иначе ни как, привет датапакам на крафтинг )
// А можно MCreator юзать?
public class MultiblockBuilder {
    //Чё нам нужно .. У меня проверка языка даже просторечие видит, ИДИ НА### Я ТЕБЕ НЕ ИС ПИШУ
    //Валидация
    //Шаблон
    //Логику отдельно?

    // на словах паттер:
    /*
    *
    * aaa - Это слой на y = 0
    * aaa
    *
    * ???
    * ?b? - эт слой на y = 1
    * ???
    *
    * строка это x или Z? По идее на координатах одно и тоже
    *
    * и т.д.
    * что равнозначну любой платформе 3x3 где поцентру сверху поставили ещё один блок, вопросики тут эт любой блок,
    * можно прописатaaaь явно что пустота
    * Цикл?
    * */
    //Predicate эт проверка, если из c# помните предикаты
    record BlockRule(String Name, Predicate<BlockState> predicate) {}
    //Ммм, сначало как хранить данные
    record PatternLayer(int Dx, int Dy, int Dz, BlockRule Rule) {}
    List<String[]> LayerArray =  new ArrayList<>()  ;
    //Нужен словарик для записи блока к букве
    Map<Character, BlockRule> Rules; // Какой Character, еба там кода внутри

    List<PatternLayer> Layers = new ArrayList<PatternLayer>();
    //Теперь это надо построить
    void Build(){
        // Валидная форма для будущей проверки структуры
        for (int y = 0; y <= LayerArray.size(); y++){
            for (int x = 0; x <= LayerArray.get(y).length ; x++){
                for (int z = 0; z <= LayerArray.get(y)[x].length(); z++){
                    char block =  LayerArray.get(y)[x].charAt(z); // Збс
                    //Нужна ли мне валидация на идиота? Не, я хуже
                    //Ладно добавлю
                    if (!Rules.containsKey(block)){ throw new RuntimeException("Ну и гавно у тебя код") ;} // аа, он говорит  про string  что я написал, бля
                    BlockRule rule = Rules.get(block); // Фига он просит проверку есть ли он
                    Layers.add(new PatternLayer(x, y, z, rule));
                }
            }
        }
    }

    //Окей, у меня есть относительные корды блоков, а от чего смотреть то??
    //Нужно смотреть от блока для клика, ага

    //Валидация постройки
    Boolean Check(Level level, BlockPos PosController){
        for (PatternLayer layer : Layers){
            //Нужно получить корду блока и считать от неё по слойно
            BlockPos pos = PosController.offset(layer.Dx, layer.Dy, layer.Dz);
            BlockState state = level.getBlockState(pos);
            if(!layer.Rule.predicate.test(state)){
                return false;
            }

        }
        return true;
    }
}
