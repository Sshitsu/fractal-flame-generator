# Fractal Flame Generator

Генератор фрактальных изображений на Scala. Программа строит изображение по алгоритму Chaos Game, распределяет вычисления между воркерами и сохраняет результат в PNG.

**Scala 2.13 · Cats Effect 3 · FS2 · Tethys · Weaver**

| [Coral Triangle](gallery/coral-triangle.png) | [Ice Fern](gallery/ice-fern.png) |
|:---:|:---:|
| [![Коралловый треугольник Серпинского](gallery/coral-triangle.png)](gallery/coral-triangle.png) | [![Синий фрактальный папоротник](gallery/ice-fern.png)](gallery/ice-fern.png) |
| **[Neon Vortex](gallery/neon-vortex.png)** | **[Polar Orbit](gallery/polar-orbit.png)** |
| [![Неоновый вихрь](gallery/neon-vortex.png)](gallery/neon-vortex.png) | [![Полярная орбита](gallery/polar-orbit.png)](gallery/polar-orbit.png) |

## Быстрый старт

Для сборки нужны JDK 21 и sbt. Версия sbt закреплена в [build.properties](project/build.properties).

```bash
git clone https://github.com/Sshitsu/fractal-flame-generator.git
cd fractal-flame-generator
sbt "run --preset party --parallelism 4 -o party.png"
```

Программа создаст `party.png` в корне проекта. Для быстрого предпросмотра можно уменьшить разрешение и число итераций.

```bash
sbt "run --config examples/party.json -w 640 -h 360 -i 100000 -o preview.png"
```

## Параллельная генерация

В [контрольном запуске](report/benchmark.md) на миллионе итераций время генерации сократилось **с 3,98 до 1,30 секунды** при переходе с одного воркера на восемь.

| Воркеры | Время генерации | Ускорение |
|---:|---:|---:|
| 1 | 3 982 мс | 1,00× |
| 2 | 1 938 мс | 2,05× |
| 4 | 1 466 мс | 2,71× |
| 8 | 1 304 мс | 3,05× |

Для каждого числа воркеров выполнен один замер на изображении 1920 × 1080 с пресетом `party` и seed `5`. Время включает объединение результатов. Цветокоррекция и запись PNG выполняются после замеров. На результат влияют процессор и прогрев JVM.

Повторить замер с [теми же параметрами](examples/party.json) можно из корня проекта.

```bash
sbt "run benchmark --config examples/party.json --parallelism 1,2,4,8 --output benchmark.md"
```

В режиме `benchmark` флаг `--output` задаёт путь к отчёту. Изображение для одного воркера сохраняется в `result.png`, как указано в JSON.

## Как строится изображение

1. [FlameGenerator](src/main/scala/tbank/academy/scala/fractals/game/flame/FlameGenerator.scala) делит итерации между воркерами и запускает их через `parTraverse`. У каждого воркера свой генератор случайных чисел с начальным значением `seed + индекс`.
2. [ChaosGame](src/main/scala/tbank/academy/scala/fractals/game/flame/ChaosGame.scala) применяет аффинные и нелинейные преобразования к точке. FS2 подаёт данные порциями до 10 000 итераций.
3. Каждый воркер накапливает число попаданий и суммы RGB в собственной таблице пикселей. [Canvas](src/main/scala/tbank/academy/scala/fractals/game/flame/Canvas.scala) объединяет таблицы после завершения вычислений. Воркерам не нужна блокировка на каждое попадание.
4. [ToneMapping](src/main/scala/tbank/academy/scala/fractals/game/image/ToneMapping.scala) переводит плотность попаданий в яркость по логарифмической шкале и применяет гамма-коррекцию перед записью PNG.

Для воспроизводимого изображения сохраняйте и seed, и число воркеров. При изменении числа воркеров меняются последовательности случайных точек.

## Настройка рендера

Параметры применяются от меньшего приоритета к большему. Базовый пресет `chill` → пресет из JSON → поля JSON → пресет из CLI → явные флаги CLI. Каждый следующий слой заменяет только заданные в нём поля.

| Параметр | Значение |
|---|---|
| `--preset` | `chill`, `energy`, `focus`, `party` |
| `--palette` | `warm`, `cold`, `neon`, `pastel`, `mono` |
| `-w`, `-h`, `-i` | Ширина, высота и число итераций |
| `--seed`, `--parallelism` | Начальное значение генератора и число воркеров |
| `-f` | Функции с весами, например `swirl:1.0,spherical:0.6`. Доступны также `linear` и `sinusoidal` |
| `-ap` | Коэффициенты аффинных преобразований через запятую, по шесть на преобразование |
| `--config`, `-o` | Путь к JSON и путь к выходному файлу |

## Проверки

```bash
sbt test
```

Тесты проверяют разбор аргументов и JSON, приоритет настроек, преобразования точек, распределение итераций и формирование отчёта. Сквозной тест запускает CLI и проверяет размеры полученного PNG.
