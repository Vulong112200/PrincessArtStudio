"""Scene compositions: several pictures placed on a simple background, 1400x1000 canvas.

Each object: (src, x, y, size, vi, en). src = "noto:<code>" or "art:<file>".
Backgrounds are flat SVG shapes with their own labels so tapping the sky says "Bầu trời · Sky".
"""
W, H = 1400, 1000

SKY = ('<rect x="0" y="0" width="1400" height="1000" fill="#BFE6FF"/>', "Bầu trời", "Sky")
NIGHT = ('<rect x="0" y="0" width="1400" height="1000" fill="#3B3563"/>', "Bầu trời đêm", "Night sky")
GRASS = ('<path d="M0,760 C300,690 600,820 900,740 C1100,690 1300,720 1400,700 L1400,1000 L0,1000 Z" fill="#8FD18A"/>', "Bãi cỏ", "Grass")
HILL = ('<path d="M0,820 C350,640 700,640 1000,800 C1150,760 1300,700 1400,720 L1400,1000 L0,1000 Z" fill="#A8DE8F"/>', "Ngọn đồi", "Hill")
SEA = ('<rect x="0" y="0" width="1400" height="1000" fill="#7FD0E8"/>', "Nước biển", "Sea water")
SAND = ('<path d="M0,860 C300,820 700,900 1000,850 C1200,820 1300,840 1400,830 L1400,1000 L0,1000 Z" fill="#F4D99B"/>', "Bãi cát", "Sand")
STAGE = ('<path d="M100,760 L1300,760 L1400,1000 L0,1000 Z" fill="#C98A5B"/>', "Sân khấu", "Stage")
CURTAIN = ('<path d="M0,0 L1400,0 L1400,90 C1200,140 1000,90 700,130 C400,90 200,140 0,90 Z" fill="#D9417A"/>', "Rèm sân khấu", "Curtain")
TABLE = ('<path d="M120,700 L1280,700 L1280,760 L120,760 Z M200,760 L250,760 L250,1000 L200,1000 Z M1150,760 L1200,760 L1200,1000 L1150,1000 Z" fill="#E7A86B"/>', "Cái bàn", "Table")
WALL = ('<rect x="0" y="0" width="1400" height="1000" fill="#FFE3EC"/>', "Bức tường", "Wall")
ROAD = ('<path d="M0,800 L1400,800 L1400,1000 L0,1000 Z" fill="#9E9AA8"/>', "Con đường", "Road")
SPACE = ('<rect x="0" y="0" width="1400" height="1000" fill="#2E2A55"/>', "Vũ trụ", "Space")

SCENES = {
    "castle": ([SKY, HILL], [
        ("noto:1f3f0", 420, 120, 560, "Lâu đài", "Castle"),
        ("noto:1f478", 60, 520, 300, "Công chúa", "Princess"),
        ("noto:1f9a2", 1050, 640, 260, "Thiên nga", "Swan"),
        ("noto:2601", 80, 60, 220, "Đám mây", "Cloud"),
        ("noto:1f338", 1000, 520, 140, "Hoa", "Flower"),
    ]),
    "unicorn": ([SKY, GRASS], [
        ("noto:1f308", 380, 40, 640, "Cầu vồng", "Rainbow"),
        ("noto:1f984", 450, 400, 480, "Kỳ lân", "Unicorn"),
        ("noto:1f9da_200d_2640", 80, 360, 300, "Nàng tiên", "Fairy"),
        ("noto:1f31f", 1100, 120, 180, "Ngôi sao", "Star"),
        ("noto:1f344", 1060, 720, 200, "Cây nấm", "Mushroom"),
    ]),
    "stage": ([WALL, STAGE, CURTAIN], [
        ("art:popstar_singer.svg", 480, 170, 600, "Ngôi sao ca nhạc", "Pop Star"),
        ("noto:1faa9", 620, 110, 160, "Quả cầu disco", "Mirror ball"),
        ("noto:1f3b8", 120, 520, 280, "Đàn ghi-ta", "Guitar"),
        ("noto:1f941", 1040, 560, 260, "Cái trống", "Drum"),
        ("noto:1f3b5", 180, 180, 160, "Nốt nhạc", "Music note"),
        ("noto:1f3b6", 1080, 200, 180, "Nốt nhạc", "Music notes"),
    ]),
    "sea": ([SEA, SAND], [
        ("noto:1f9dc_200d_2640", 520, 260, 420, "Nàng tiên cá", "Mermaid"),
        ("noto:1f420", 120, 140, 240, "Cá nhiệt đới", "Tropical fish"),
        ("noto:1f419", 1050, 560, 280, "Bạch tuộc", "Octopus"),
        ("noto:1f422", 120, 600, 260, "Con rùa", "Turtle"),
        ("noto:1f42c", 1000, 100, 280, "Cá heo", "Dolphin"),
        ("noto:1fab8", 400, 740, 200, "San hô", "Coral"),
        ("noto:1f41a", 860, 820, 140, "Vỏ ốc", "Shell"),
    ]),
    "pets": ([WALL, ('<path d="M0,780 L1400,780 L1400,1000 L0,1000 Z" fill="#E9C9A6"/>', "Sàn nhà", "Floor")], [
        ("noto:1f415", 120, 440, 460, "Cún con", "Puppy"),
        ("noto:1f408", 760, 480, 420, "Mèo con", "Kitty"),
        ("noto:1f430", 560, 160, 260, "Con thỏ", "Rabbit"),
        ("noto:1f9b4", 560, 820, 160, "Khúc xương", "Bone"),
        ("noto:1f99c", 1120, 120, 220, "Con vẹt", "Parrot"),
    ]),
    "farm": ([SKY, GRASS], [
        ("noto:1f42e", 80, 420, 380, "Con bò", "Cow"),
        ("noto:1f437", 520, 560, 300, "Con heo", "Pig"),
        ("noto:1f414", 880, 520, 280, "Con gà", "Chicken"),
        ("noto:1f69c", 980, 160, 340, "Máy cày", "Tractor"),
        ("noto:1f424", 1180, 780, 160, "Gà con", "Chick"),
        ("noto:2600", 80, 40, 220, "Mặt trời", "Sun"),
    ]),
    "jungle": ([SKY, GRASS], [
        ("noto:1f981", 520, 420, 420, "Sư tử", "Lion"),
        ("noto:1f992", 60, 120, 480, "Hươu cao cổ", "Giraffe"),
        ("noto:1f418", 960, 400, 400, "Con voi", "Elephant"),
        ("noto:1f435", 620, 80, 260, "Con khỉ", "Monkey"),
    ]),
    "garden": ([SKY, GRASS], [
        ("noto:1f33b", 120, 300, 440, "Hoa hướng dương", "Sunflower"),
        ("noto:1f337", 560, 520, 300, "Hoa tulip", "Tulip"),
        ("noto:1f98b", 900, 140, 300, "Bươm bướm", "Butterfly"),
        ("noto:1f41d", 620, 160, 200, "Con ong", "Bee"),
        ("noto:1f40c", 1000, 720, 240, "Ốc sên", "Snail"),
        ("noto:1f41e", 900, 560, 160, "Bọ rùa", "Ladybug"),
    ]),
    "sweets": ([WALL, TABLE], [
        ("noto:1f382", 470, 260, 460, "Bánh sinh nhật", "Birthday cake"),
        ("noto:1f9c1", 160, 440, 280, "Bánh cupcake", "Cupcake"),
        ("noto:1f369", 980, 470, 260, "Bánh donut", "Donut"),
        ("noto:1f36d", 120, 100, 220, "Kẹo mút", "Lollipop"),
        ("noto:1f366", 1100, 90, 220, "Cây kem", "Ice cream"),
    ]),
    "fruits": ([WALL, TABLE], [
        ("noto:1f349", 450, 380, 360, "Dưa hấu", "Watermelon"),
        ("noto:1f34e", 160, 460, 260, "Quả táo", "Apple"),
        ("noto:1f34c", 880, 440, 300, "Quả chuối", "Banana"),
        ("noto:1f353", 820, 150, 200, "Dâu tây", "Strawberry"),
        ("noto:1f347", 300, 120, 240, "Chùm nho", "Grapes"),
        ("noto:1f34d", 1120, 300, 240, "Quả dứa", "Pineapple"),
    ]),
    "space": ([SPACE], [
        ("noto:1f680", 560, 260, 440, "Tên lửa", "Rocket"),
        ("noto:1fa90", 80, 120, 340, "Hành tinh", "Planet"),
        ("noto:1f319", 1060, 80, 260, "Mặt trăng", "Moon"),
        ("noto:1f30d", 1000, 600, 320, "Trái Đất", "Earth"),
        ("noto:1f469_200d_1f680", 140, 580, 300, "Phi hành gia", "Astronaut"),
        ("noto:2b50", 520, 80, 120, "Ngôi sao", "Star"),
    ]),
    "city": ([SKY, ROAD], [
        ("noto:1f68c", 80, 540, 420, "Xe buýt", "Bus"),
        ("noto:1f697", 560, 640, 300, "Ô tô", "Car"),
        ("noto:1f6b2", 920, 640, 280, "Xe đạp", "Bicycle"),
        ("noto:2708", 860, 80, 340, "Máy bay", "Airplane"),
        ("noto:1f681", 200, 80, 300, "Trực thăng", "Helicopter"),
    ]),
    "trungthu": ([NIGHT, HILL], [
        ("noto:1f315", 560, 60, 300, "Trăng rằm", "Full moon"),
        ("art:starlantern.svg", 140, 300, 340, "Đèn ông sao", "Star lantern"),
        ("noto:1f3ee", 1000, 260, 260, "Đèn lồng", "Lantern"),
        ("noto:1f96e", 600, 640, 260, "Bánh trung thu", "Mooncake"),
        ("noto:1f430", 980, 640, 260, "Chú thỏ", "Rabbit"),
    ]),
    "birthday": ([WALL, TABLE], [
        ("noto:1f382", 500, 300, 420, "Bánh sinh nhật", "Birthday cake"),
        ("noto:1f388", 120, 80, 300, "Bóng bay", "Balloon"),
        ("noto:1f381", 140, 460, 260, "Hộp quà", "Gift"),
        ("noto:1f9f8", 1000, 420, 300, "Gấu bông", "Teddy bear"),
        ("noto:1f389", 1040, 80, 240, "Pháo giấy", "Party popper"),
    ]),
}
