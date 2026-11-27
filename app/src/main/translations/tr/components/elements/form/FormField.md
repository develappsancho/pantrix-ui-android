# components/elements/form/FormField.kt

> One field in a form: its value, its rules, and whether it is currently in error.
Bir formdaki bir alan: değeri, kuralları ve şu an hatalı olup olmadığı.

> `id` doubles as the component's automation tag, so a form-bound component needs no `tagKey` — the field already carries a stable, locale-independent name.
`id` aynı zamanda bileşenin otomasyon etiketidir: forma bağlı bir bileşen `tagKey` istemez, alan zaten değişmeyen ve dilden bağımsız bir ad taşır.

> `@Stable` for the same reason as `FormState`: `value`, `error` and `touched` are snapshot state, and `isAttached` is bookkeeping that composition never reads.
`@Stable`, `FormState`'teki nedenle: `value`, `error` ve `touched` snapshot durumudur; `isAttached` ise kompozisyonun hiç okumadığı bir kayıttır.

> The field's name in its form, and the automation tag of the component bound to it.
Alanın formdaki adı, ve ona bağlanan bileşenin otomasyon etiketi.

> What the field holds now: its first value until the user gives another, and that value again after a reset.
Alanın şu anda tuttuğu: kullanıcı başka bir değer verene kadar ilk değeri, sıfırlandıktan sonra yine o değer.

> The message to show, or null.
Gösterilecek mesaj, ya da null.

> Stays null until the field has been `touched` or the form has been submitted. Showing "Required" the instant a form opens tells the user they have done something wrong before they have done anything at all.
Alan dokunulana (`touched`) ya da form gönderilene kadar null kalır. Form açılır açılmaz "Zorunlu" göstermek, kullanıcıya daha bir şey yapmadan yanlış bir şey yaptığını söyler.

> True once the user has interacted with this field.
Kullanıcı bu alanla bir kez etkileştiğinde true.

> What the field is focused by: the component bound to it attaches it, and a submit that finds the field in error moves the focus there.
Alanın odaklandığı şey: alana bağlı bileşen onu bağlar ve alanı hatalı bulan bir gönderim odağı oraya taşır.

> the value the user has given the field.
kullanıcının alana verdiği değer.

> Called by components on change. Re-validates only once the field has been touched.
Bileşenler değişiklikte çağırır. Alanı yalnızca dokunulduktan sonra yeniden doğrular.

> Called by components on blur. Marks touched and validates, which is the usual moment to show an error.
Bileşenler odak gidince çağırır. Alanı dokunulmuş sayar ve doğrular: bir hatayı göstermenin olağan anı budur.

> Runs every rule and publishes the first failure. Returns true when the field is valid.
Her kuralı çalıştırır ve geçmeyen ilkini yayımlar. Alan geçerliyse true döner.

> Whether the field would pass, without publishing an error the user has not earned yet.
Kullanıcının henüz hak etmediği bir hatayı yayımlamadan alanın geçip geçmeyeceği.

> the value the field holds from now on.
alanın bundan sonra tuttuğu değer.

> Puts the field back as it was before the user touched it: `newValue` as its value, and no error.
Alanı kullanıcı dokunmadan önceki hâline döndürür: değeri `newValue`, hatası yok.
