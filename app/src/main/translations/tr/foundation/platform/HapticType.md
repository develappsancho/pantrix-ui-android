# foundation/platform/HapticType.kt

> Haptic feedback, abstracted so components state intent rather than the view's feedback constants.
Dokunsal geri bildirim, soyutlanmış: bileşenler view'un geri bildirim sabitlerini değil, niyetlerini söyler.

> A test and a preview get `NoOp`, and components can call it unconditionally.
Bir test ve bir önizleme `NoOp` alır; bileşenler de onu koşulsuz çağırabilir.

> Plays the device's pattern for `type`; nothing where the device has no motor or its user turned haptics off.
Cihazın `type` için desenini çalar; cihazın motoru olmayan ya da kullanıcısının dokunsalı kapattığı yerde bir şey çalmaz.

> The haptics that play nothing: what a composition outside a theme gets.
Hiçbir şey çalmayan dokunsal: bir temanın dışındaki bir kompozisyonun aldığı.

> What a haptic is communicating, not which motor pattern to play.
Bir dokunsalın ne söylediği, hangi motor deseninin çalınacağı değil.

> Moving through options: a radio group, a slider tick, a segmented control.
Seçenekler arasında gezinmek: bir radyo grubu, bir kaydırıcının bir çentiği, bir segment kontrolü.

> A switch or a checkbox turned on.
Açılan bir anahtar ya da işaretlenen bir onay kutusu.

> A switch or a checkbox turned off.
Kapanan bir anahtar ya da işareti kaldırılan bir onay kutusu.

> An action that has succeeded: a form sent, a file saved.
Başarılı olmuş bir eylem: gönderilen bir form, kaydedilen bir dosya.

> Something that needs the user's attention before it goes wrong.
Ters gitmeden önce kullanıcının dikkatini isteyen bir şey.

> An action that has failed, or a value that is not accepted.
Başarısız olmuş bir eylem ya da kabul edilmeyen bir değer.

> A generic bump for a completed drag or a snap.
Biten bir sürükleme ya da bir yerine oturma için genel bir vuruş.

> A press that has been held long enough to mean something of its own: a tooltip that comes up under the finger, a menu a held press opens. It tells the finger that its lifting will not be a tap.
Kendi başına bir anlam taşıyacak kadar uzun tutulmuş bir basış: parmağın altında çıkan bir tooltip, tutulan bir basışın açtığı bir menü. Parmağa, kalkışının bir dokunuş olmayacağını söyler.

> A key of a keyboard the app draws itself, going down under the finger: a game's letters, a pin's digits.
Uygulamanın kendi çizdiği bir klavyenin, parmağın altında inen bir tuşu: bir oyunun harfleri, bir pin'in rakamları.

> The device's haptics: the view's own haptic feedback, which follows the system's haptics setting.
Cihazın dokunsalı: view'un kendi dokunsal geri bildirimi; sistemin dokunsal ayarına uyar.

> The haptics in effect, which `PantrixTheme` provides: what `PantrixTheme.haptics` reads. Outside a theme, `PantrixHaptics.NoOp`.
Geçerli dokunsal geri bildirim; `PantrixTheme` sağlar ve `PantrixTheme.haptics` bunu okur. Bir temanın dışında `PantrixHaptics.NoOp`.
