# Game Center

Ứng dụng JavaFX gom nhiều mini game. Hiện có **Cờ vua** (2 người, chơi với máy, với Claude, với Gemini).

## Chạy

Cần JDK 17 trở lên (`JAVA_HOME` phải trỏ tới JDK đó). Không cần cài Maven, dùng wrapper có sẵn:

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
├── menu/
│   └── MenuController.java   băng chuyền chọn game
└── chess/
    ├── model/                luật cờ, không phụ thuộc JavaFX
    │   ├── Board, Game, Rules, Promotion, Pos, Move, Side
    │   └── piece/            Piece, SlidingPiece, King, Queen, Rook, Bishop, Knight, Pawn
    ├── ai/                   người chơi máy
    │   ├── ChessPlayer       interface chung
    │   ├── MinimaxPlayer     máy tự tính (negamax + alpha-beta)
    │   ├── LlmPlayer         phần chung khi gọi AI qua API
    │   └── ClaudePlayer, GeminiPlayer
    └── ui/
        └── ChessController.java

src/main/resources/com/gamecenter/
├── menu/menu.fxml, menu/images/   ảnh thẻ game
└── chess/chess.fxml, chess/pieces/ ảnh quân cờ (tuỳ chọn: den_xe.png, trang_hau.png, ...;
                                    không có thì hiện ký tự ♔♕♖)
```

Thêm game mới: tạo package `com.gamecenter.<tengame>` (+ `opens ... to javafx.fxml` trong `module-info.java`),
FXML trong `resources/com/gamecenter/<tengame>/`, rồi mở nó trong `MenuController.openGame()`.

## Đối chiếu với project cũ (`com.example.demo2`)

| Cũ | Mới |
|---|---|
| `HelloApplication` | `GameCenterApp` |
| `ui/ui_cotroller` + `game.fxml` | `menu/MenuController` + `menu/menu.fxml` |
| `game/covua/ui/BoardController` + `banco.fxml` | `chess/ui/ChessController` + `chess/chess.fxml` |
| `game/covua/Core/*` | `chess/model/*` |
| `gg` (đầu hàng) | `Game.resign()` |
| `quanco/vua, hau, xe, tuong, ma, tot` | `piece/King, Queen, Rook, Bishop, Knight, Pawn` |
| `SilidingPiece` | `SlidingPiece` |
| `choivoimay` | `ai/MinimaxPlayer` |
| `claudeplayer`, `geminiplayer` | `ai/ClaudePlayer`, `ai/GeminiPlayer` (phần trùng gộp vào `LlmPlayer`) |
