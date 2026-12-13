# Game Center

Ứng dụng JavaFX gom nhiều mini game. Hiện có **Cờ caro**, **Cờ vua** và **Đẩy thùng**.

## Chạy

Cần JDK 27 (theo `maven.compiler.release` trong `pom.xml`) (`JAVA_HOME` phải trỏ tới JDK đó). Không cần cài Maven, dùng wrapper có sẵn:

```
mvnw.cmd clean javafx:run      (Windows, cmd)
.\mvnw.cmd clean javafx:run    (Windows, PowerShell)
./mvnw clean javafx:run        (Git Bash / macOS / Linux)
```

Chạy test: `mvnw.cmd test`

Chơi với Claude / Gemini cần đặt biến môi trường `ANTHROPIC_API_KEY` / `GEMINI_API_KEY`;
thiếu key hoặc lỗi mạng thì máy (minimax) tự đi thay.

## Cấu trúc

```
src/main/java/com/gamecenter/
├── GameCenterApp.java        mở cửa sổ menu
├── Launcher.java             main() để chạy từ IDE
├── menu/MenuController.java  băng chuyền chọn game
├── caro/                     cờ caro 15x15 (ghép từ project FirstJavaFX)
│   ├── CaroBoard             bàn cờ + kiểm tra thắng, không phụ thuộc JavaFX
│   ├── CaroAI                máy: VCF/VCT + alpha-beta có bảng băm, hình cờ tính tăng dần
│   └── CaroController        giao diện Canvas, hiệu ứng, đi lại, tỉ số
├── daythung/                 đẩy thùng (Sokoban)
│   ├── DayThungGame          luật chơi: đọc bản đồ XSB, đi/đẩy, đi lại, kiểm tra thắng
│   ├── DayThungLevels        các màn chơi
│   └── DayThungController    giao diện Canvas pixel art, phím điều khiển, hiệu ứng trượt
└── covua/                    cờ vua
    ├── Core/                 Board, Game, Rules, Move, Pos, Side, Promotion, choivoimay (máy), claudeplayer, geminiplayer
    ├── quanco/               Piece, SilidingPiece, vua, hau, xe, tuong, ma, tot
    └── ui/BoardController

src/main/resources/com/gamecenter/
├── menu/menu.fxml, menu/images/   ảnh thẻ game
├── caro/caro.fxml
├── daythung/daythung.fxml
└── covua/banco.fxml
```

Thêm game mới: tạo package `com.gamecenter.<tengame>` (+ `opens ... to javafx.fxml` trong `module-info.java`),
FXML trong `resources/com/gamecenter/<tengame>/`, rồi mở nó trong `MenuController.openGame()`.

## Cờ caro

- Chế độ: chơi với máy (chọn bạn hay máy đi trước) hoặc 2 người; độ khó Dễ / Vừa / Khó.
- Luật tự do: từ 5 quân liên tiếp trở lên là thắng. X luôn đi trước.
- Phím tắt: `Ctrl+Z` đi lại (chơi với máy thì lùi về lượt của bạn), `F2` ván mới.
- Đổi chế độ hoặc người đi trước sẽ bắt đầu ván mới; đổi độ khó có hiệu lực từ nước tiếp theo của máy.

| FirstJavaFX (cũ) | game-center-v1 |
|---|---|
| `Main` | bỏ, mở từ thẻ "CỜ CARO" trong menu |
| `CaroBoard` | `caro/CaroBoard` (+ `remove`, `winLine`) |
| `CaroAI` (độ khó là chuỗi) | `caro/CaroAI` (`CaroAI.Level`, `cancel()`) |
| `CaroGameController` + `Carogame.fxml` | `caro/CaroController` + `caro/caro.fxml` |

## Đẩy thùng

- Đẩy hết thùng vào ô đích (chấm đỏ); mỗi lần chỉ đẩy được 1 thùng, không kéo được.
- Phím: mũi tên hoặc `W A S D` để đi, `Z` đi lại, `R` chơi lại màn, `N` (hoặc `Enter` khi đã thắng) sang màn tiếp.
- Thêm màn: thêm 1 mảng vào `DayThungLevels.ALL` theo định dạng XSB
  (`#` tường, `.` đích, `$` thùng, `*` thùng trên đích, `@` người, `+` người trên đích).
  `DayThungGameTest.everyLevelIsSolvable` tự giải mọi màn (BFS) nên màn không giải được sẽ làm test đỏ.
