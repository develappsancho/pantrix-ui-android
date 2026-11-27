# foundation/platform/NumberKeyboard.kt

> The keyboard for a field a number is typed in, with `imeAction` on a key of it.
Sayı yazılan bir alanın klavyesi; `imeAction` klavyenin bir tuşundadır.

> A field of numbers asks for `KeyboardType.Number` and, where it has something to do once the number is typed, to open a page or to go on to the next field, for an `ImeAction` with it. Android's keyboard of numbers shows the action on a key of its own, and a keyboard plugged in sends it with Enter. The field itself keeps out what is no number, as with an `InputTransformation`: a keyboard of numbers has a sign and a separator, and one plugged in has every letter.
Sayı alanı `KeyboardType.Number` ister; sayı yazılınca yapacak bir şeyi varsa, bir sayfayı açmak ya da sonraki alana geçmek gibi, yanında bir `ImeAction` da ister. Android'in sayı klavyesi eylemi kendi tuşunda gösterir, takılı bir klavye de onu Enter ile gönderir. Alanın kendisi, bir `InputTransformation` ile olduğu gibi, sayı olmayanı dışarıda tutar: sayı klavyesinde bir işaret ve bir ayırıcı, takılı bir klavyede de bütün harfler vardır.

> what the keyboard's action key does and shows: `ImeAction.Go`, `ImeAction.Next`, `ImeAction.Done`.
Klavyenin eylem tuşunun yaptığı ve gösterdiği: `ImeAction.Go`, `ImeAction.Next`, `ImeAction.Done`.

> whether the number has a fraction: `KeyboardType.Decimal` in place of `KeyboardType.Number`, which puts a decimal separator on the keyboard.
Sayının kesirli olup olmadığı: `KeyboardType.Number` yerine `KeyboardType.Decimal`, bu da klavyeye bir ondalık ayırıcı koyar.
