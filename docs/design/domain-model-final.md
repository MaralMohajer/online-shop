# مدل دامنه و ساختار پیاده‌سازی فروشگاه اینترنتی

**نسخه نهایی مطابق کد فعلی**  
زبان اجرا: Java 17؛ برنامهٔ خط فرمان؛ داده‌ها در حافظه.  
مبنای این سند: `src/main/java/org/example` و سه راهنمای موجود در `docs/requirements`.

## ۱. مرز سیستم و لایه‌ها

برنامه یک فروشگاه اینترنتی شبیه‌سازی‌شده برای مهمان، مشتری و مدیر است. `Main` وابستگی‌ها را می‌سازد، `DemoData` دادهٔ نمایشی را بارگذاری می‌کند و `MainMenuCli` رابط ترمینال را راه می‌اندازد. اطلاعات کاربران، محصولات، سبدها، سفارش‌ها، نظرات و سوابق تغییر موجودی در `Map` و `List` داخل حافظه نگهداری می‌شوند؛ با پایان برنامه از بین می‌روند. پایگاه داده و سرویس پرداخت یا پیام‌رسان بیرونی وجود ندارد. درگاه پرداخت و ارسال پیام هر دو پیاده‌سازی شبیه‌سازی‌شده دارند.

| لایه | بسته/کلاس | مسئولیت |
| --- | --- | --- |
| Model | `org.example.model` | موجودیت‌ها، اشیای مقداری، enumها و قواعد محلی دامنه؛ بدون وابستگی به CLI یا Service |
| Service | `org.example.service` | اجرای سناریوها، نگهداری داده‌های درون‌حافظه‌ای و هماهنگی موجودیت‌ها |
| CLI | `org.example.cli` | دریافت ورودی، انتخاب‌های منو و نمایش نتیجه یا خطا |
| راه‌اندازی | `Main`, `DemoData` | اتصال وابستگی‌ها و دادهٔ نمونه |

## ۲. موجودیت‌ها

| موجودیت | هویت و وضعیت | رفتار و قانون اصلی |
| --- | --- | --- |
| `User` | `id`، ایمیل/موبایل، هش رمز، نقش، آدرس‌ها و آدرس پیش‌فرض | دست‌کم یک راه تماس؛ تغییر اطلاعات تماس، رمز و آدرس‌ها؛ نقش `CUSTOMER` یا `ADMIN` |
| `Category` | `id`، نام و وضعیت فعال | نام خالی مجاز نیست؛ دسته می‌تواند غیرفعال شود |
| `Product` | `id`، اطلاعات کالا، دسته، موجودی، وضعیت فعال، زمان ایجاد، تعداد فروش و امتیازها | موجودی نامنفی؛ فروش فقط برای کالای فعال با موجودی کافی؛ امتیاز هر مشتری جایگزین امتیاز قبلی او می‌شود |
| `Cart` | `ownerId` و اقلام به کلید شناسهٔ محصول | هر محصول یک قلم؛ افزودن دوباره تعداد را جمع می‌کند؛ مبلغ کل از قیمت فعلی محصول محاسبه می‌شود |
| `Order` | `id`، `customerId`، اقلام خرید، آدرس ارسال، وضعیت، تلاش‌های پرداخت و زمان ایجاد | از سبد غیرخالی ساخته می‌شود؛ اقلامْ عکس لحظهٔ ثبت سفارش هستند؛ تنها پرداخت موفق با مبلغ برابر، سفارش را `PAID` می‌کند |
| `Payment` | `id`، `orderId`، مبلغ، وضعیت، مرجع تراکنش و زمان | هر تلاش پرداخت یک رکورد مستقل و تغییرناپذیر است؛ پرداخت ناموفق قابل تکرار است |
| `Review` | `id`، شناسهٔ محصول و نویسنده، متن و زمان | متن غیرخالی با حداکثر ۵۰۰ نویسه؛ انتشار فقط پس از خرید پرداخت‌شده توسط همان مشتری |

### روابط و چندیّت

| رابطه | چندیّت | نمایش در کد |
| --- | --- | --- |
| `User` ← `Address` | یک کاربر، صفر تا چند آدرس | `User.addresses: Map<String, Address>`؛ نگهداری ترکیبی |
| `User` ← `Cart` | یک کاربر، حداکثر یک سبد فعال | `CartService.carts` با کلید شناسهٔ کاربر |
| `Cart` ← `CartItem` | یک سبد، صفر تا چند قلم | `Cart.items`؛ نگهداری ترکیبی |
| `CartItem` → `Product` | هر قلم، یک محصول | ارجاع مستقیم به شیء محصول |
| `Product` → `Category` | هر محصول، یک دسته | فیلد `Product.category` |
| `User` ← `Order` | یک کاربر، صفر تا چند سفارش | `Order.customerId`؛ ارجاع با شناسه |
| `Order` ← `OrderItem` | یک سفارش، یک تا چند قلم | `Order.items`؛ نگهداری ترکیبی |
| `Order` ← `Payment` | یک سفارش، صفر تا چند تلاش | `Order.payments`؛ نگهداری ترکیبی |
| `Order` → `Address` | صفر یا یک آدرس ارسال | `Order.shippingAddress`؛ تا انتخاب آدرس تهی است |
| `Review` → `User`, `Product` | هر نظر یک نویسنده و یک محصول | هر دو با شناسه ذخیره می‌شوند |
| `StockChange` → `Product` | هر رکورد مربوط به یک محصول | `productId`؛ سابقه در `InventoryService` |

رابطه‌هایی که فقط با شناسه ذخیره می‌شوند، ارجاع مستقیم شیء نیستند. `OrderItem` نیز شناسه، نام و قیمت لحظهٔ خرید را نگه می‌دارد؛ تغییر بعدی محصول سفارش قدیمی را تغییر نمی‌دهد.

## ۳. اشیای مقداری و enumها

| نوع | داده و قاعده |
| --- | --- |
| `Money` | `BigDecimal` نامنفی با حداکثر دو رقم اعشار؛ جمع و ضرب در تعداد |
| `Quantity` | عدد صحیح مثبت؛ جمع تعداد |
| `Rating` | عدد صحیح از ۱ تا ۵ |
| `Email` | نشانی با قالب معتبر؛ مقدار به حروف کوچک نگهداری می‌شود |
| `PhoneNumber` | موبایل با قالب `09xxxxxxxxx` |
| `Address` | نام گیرنده، موبایل، کشور، شهر، نشانی، کد پستی ده‌رقمی و عنوان؛ رشته‌ها خالی نیستند |
| `CartItem` | ارجاع محصول و تعداد؛ مبلغ قلم از قیمت فعلی محصول |
| `OrderItem` | شناسه، نام و قیمت واحد در زمان سفارش و تعداد؛ مبلغ قلم از این عکس محاسبه می‌شود |
| `ProductDetails` | نام، توضیح، برند، قیمت، دسته و پیوند تصاویر برای ایجاد/ویرایش محصول |
| `ProductFilter` | دسته، بازهٔ قیمت، برند، حداقل امتیاز و شرط موجودی؛ حداقل قیمت از حداکثر بیشتر نیست |
| `StockChange` | شناسهٔ محصول، تغییر غیرصفر، موجودی پس از تغییر، شناسهٔ مدیر و زمان |
| `PaymentResult` | پاسخ درگاه: موفقیت، مبلغ پرداخت‌شده و مرجع تراکنش |

`UserRole = {CUSTOMER, ADMIN}`؛ `OrderStatus = {PENDING_PAYMENT, PAID}`؛ `PaymentStatus = {SUCCESSFUL, FAILED}`؛ `ProductSortType = {CHEAPEST, MOST_EXPENSIVE, NEWEST, MOST_POPULAR, TOP_RATED}`. پرداخت ناموفق، وضعیت سفارش را تغییر نمی‌دهد.

## ۴. سرویس‌ها و وابستگی‌ها

| سرویس | وابستگی سازنده | مسئولیت و داده |
| --- | --- | --- |
| `UserService` | `PasswordHasher` | ثبت مشتری/مدیر، یکتایی ایمیل و موبایل، اطلاعات حساب و آدرس‌ها؛ `users` |
| `AuthService` | `UserService`, `PasswordHasher` | ورود، خروج و کنترل نشست/نقش؛ `currentUser` |
| `PasswordResetService` | `UserService`, `NotificationSender` | صدور کد شش‌رقمی با `SecureRandom` و بازیابی یک‌بارمصرف؛ `resetCodes` |
| `CategoryService` | — | ایجاد و خواندن دسته‌های فعال؛ `categories` |
| `ProductService` | `CategoryService` | جست‌وجو، فیلتر، مرتب‌سازی و مدیریت کاتالوگ؛ دستهٔ محصول باید در سیستم موجود و فعال باشد؛ `products` |
| `InventoryService` | `ProductService` | تغییر موجودی به دست مدیر و ثبت سابقه؛ `stockHistory` |
| `CartService` | `ProductService` | سبد هر مشتری و تغییر اقلام؛ `carts` |
| `OrderService` | `CartService`, `UserService` | ساخت سفارش، انتخاب آدرس، خواندن سفارش‌های مجاز و بررسی خرید؛ `orders` |
| `PaymentService` | `PaymentGateway` | درخواست مبلغ واقعی سفارش و ارزیابی نتیجهٔ درگاه |
| `OrderPaymentService` | `OrderService`, `ProductService`, `PaymentService` | پرداخت سفارش موجود، بررسی دوبارهٔ موجودی و کسر آن پس از موفقیت |
| `ReviewService` | `ProductService`, `OrderService` | نظر و امتیازِ خریدار و فهرست نظرات؛ `reviews` |
| `PasswordHasher` | — | هش SHA-256 رمز؛ رمز خام ذخیره نمی‌شود |
| `SimulatedPaymentGateway` | `Random`, نرخ موفقیت | پیاده‌سازی `PaymentGateway` با موفقیت احتمالی |
| `ConsoleNotificationSender` | — | پیاده‌سازی `NotificationSender`؛ پیام را در ترمینال چاپ می‌کند |

`PaymentGateway` فقط `charge(orderId, amount)` و `NotificationSender` فقط `send(contact, message)` را تعریف می‌کنند. این دو واسط امکان جایگزینی سازوکار پرداخت و اعلان را بدون تغییر سرویس مصرف‌کننده فراهم می‌کنند. ساخت پیاده‌سازی‌های واقعی فقط در `Main` انجام می‌شود.

## ۵. سناریوهای اصلی

### ثبت‌نام، ورود و بازیابی رمز

`AuthCli.register` ورودی را به `UserService.registerCustomer` می‌دهد. سرویس یکتایی راه تماس و حداقل طول ۸ نویسهٔ رمز را بررسی می‌کند و فقط هش را به `User` می‌دهد. `AuthService.login` با ایمیل یا موبایل و هش رمز ورود را بررسی می‌کند؛ حساب ناموجود و رمز اشتباه یک پیام مشترک دارند. `PasswordResetService.requestPasswordReset` کد را به `NotificationSender` می‌دهد؛ `resetPassword` پس از تطبیق کد، رمز را از طریق `UserService` عوض و کد را حذف می‌کند.

### خرید و پرداخت

`CartService` محصول فعال را به سبد می‌افزاید. `OrderService.checkout` از سبد غیرخالی سفارش می‌سازد و سپس سبد را خالی می‌کند. آدرس ارسال از آدرس‌های همان کاربر انتخاب می‌شود. `OrderPaymentService.payOrder` مالکیت سفارش، قابلیت پرداخت و موجودی همهٔ اقلام را بررسی می‌کند، سپس `PaymentService.pay` مبلغ محاسبه‌شدهٔ سفارش را به درگاه می‌فرستد. نتیجه در `Order` ثبت می‌شود. تنها در صورت موفقیت تأییدشده، وضعیت `PAID` و موجودی محصولات تغییر می‌کند؛ در شکست، سفارش `PENDING_PAYMENT` می‌ماند و قابل تلاش دوباره است. سفارش پرداخت‌شده دوباره پرداخت نمی‌شود.

### نظر، امتیاز و موجودی

`ReviewService` با `OrderService.hasPurchased` خرید پرداخت‌شده را بررسی می‌کند. فقط پس از آن نظر یا امتیاز ثبت می‌شود. `InventoryService.changeStock` نقش مدیر، وجود محصول و محدودهٔ موجودی را بررسی می‌کند؛ تغییر موفق را با زمان و شناسهٔ مدیر ثبت می‌کند. جمع موجودی با محاسبهٔ `long` کنترل می‌شود تا سرریز `int` پذیرفته نشود.

## ۶. رابط ترمینال و راه‌اندازی

| کلاس | وابستگی‌های اصلی | کارکرد |
| --- | --- | --- |
| `MainMenuCli`, `Menu`, `InputReader` | سرویس احراز هویت، CLIها، `Scanner` | منوها، خواندن ورودی و نمایش خطا |
| `AuthCli` | `AuthService`, `PasswordResetService`, `UserService` | ثبت‌نام، ورود، خروج و بازیابی رمز |
| `AccountCli` | `AuthService`, `UserService` | پروفایل و آدرس‌ها |
| `ProductCli` | `ProductService`, `CategoryService`, `ReviewService` | نمایش، جست‌وجو، فیلتر و مرتب‌سازی محصولات |
| `CartCli` | `AuthService`, `CartService` | عملیات سبد |
| `OrderCli` | `AuthService`, `OrderService`, `OrderPaymentService`, `UserService`, `AccountCli` | ثبت سفارش، انتخاب آدرس، پرداخت و تاریخچه |
| `ReviewCli` | `AuthService`, `ReviewService` | نظر، امتیاز و نمایش نظرات |
| `AdminCli` | `AuthService`, `ProductService`, `InventoryService`, `CategoryService`, `OrderService` | محصول، موجودی و سفارش‌های مدیر |

`Main` سرویس‌ها و CLIها را می‌سازد. `DemoData.seed` یک مدیر، یک مشتری با آدرس، دسته‌ها و محصولات نمونه را می‌افزاید. درگاه پرداخت شبیه‌سازی‌شده با نرخ موفقیت ۰٫۸ و اعلان ترمینالی استفاده می‌شود. `Main` در انتها `MainMenuCli.start()` را اجرا می‌کند.

## ۷. تغییرات طراحی نسبت به مدل اولیه

- بازیابی رمز از `AuthService` به `PasswordResetService` منتقل شد؛ احراز هویت و بازیابی دلیل تغییر جداگانه دارند.
- تغییر موجودی و سابقهٔ آن از `ProductService` به `InventoryService` منتقل شد.
- هماهنگی پرداخت از `OrderService` به `OrderPaymentService` منتقل شد.
- دادهٔ نمونه از `Main` به `DemoData` منتقل شد تا نقطهٔ ورود فقط وابستگی‌ها را متصل کند.
- جمع موجودی از نظر سرریز عدد صحیح بررسی می‌شود.

این سند شرح نسخهٔ پیاده‌سازی‌شده است. PDF و تصاویر قدیمی در `docs/archive` صرفاً سابقهٔ طراحی پیش از ریفکتور هستند. Domain Storyها برای این بازنگری تغییر داده نشده‌اند.

## پیوست: فهرست دقیق کلاس‌ها

این فهرست از نسخهٔ فعلی کد تولید شده و شامل فیلدها و امضاهای متدهاست. نام بسته‌های تکراری کوتاه شده است.

### Model

```text
public final class Address extends java.lang.Record {
  private final java.lang.String receiverName;
  private final PhoneNumber phone;
  private final java.lang.String country;
  private final java.lang.String city;
  private final java.lang.String streetAddress;
  private final java.lang.String postalCode;
  private final java.lang.String title;
  private static final int POSTAL_CODE_LENGTH;
  private static final java.util.regex.Pattern POSTAL_CODE_PATTERN;
  public Address(java.lang.String, PhoneNumber, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public java.lang.String formatted();
  private static java.lang.String requireText(java.lang.String, java.lang.String);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String receiverName();
  public PhoneNumber phone();
  public java.lang.String country();
  public java.lang.String city();
  public java.lang.String streetAddress();
  public java.lang.String postalCode();
  public java.lang.String title();
  static {};
}
public class Cart {
  private final java.lang.String ownerId;
  private final java.util.Map<java.lang.String, CartItem> items;
  public Cart(java.lang.String);
  public void addProduct(Product, Quantity);
  public void changeQuantity(java.lang.String, Quantity);
  public void removeProduct(java.lang.String);
  public void clear();
  public Money totalAmount();
  public java.util.List<CartItem> getItems();
  public boolean isEmpty();
  public java.lang.String getOwnerId();
  private CartItem requireItem(java.lang.String);
  private static void requireStock(Product, Quantity);
}
public final class CartItem extends java.lang.Record {
  private final Product product;
  private final Quantity quantity;
  public CartItem(Product, Quantity);
  public java.lang.String productId();
  public Money subtotal();
  public CartItem withQuantity(Quantity);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public Product product();
  public Quantity quantity();
}
public class Category {
  private final java.lang.String id;
  private java.lang.String name;
  private boolean active;
  public Category(java.lang.String);
  public void deactivate();
  public boolean isActive();
  public java.lang.String getId();
  public java.lang.String getName();
}
public final class Email extends java.lang.Record {
  private final java.lang.String value;
  private static final java.util.regex.Pattern EMAIL_PATTERN;
  public Email(java.lang.String);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String value();
  static {};
}
public final class Money extends java.lang.Record implements java.lang.Comparable<Money> {
  private final java.math.BigDecimal amount;
  public static final Money ZERO;
  private static final int SCALE;
  public Money(java.math.BigDecimal);
  public static Money of(java.lang.String);
  public Money add(Money);
  public Money multiply(Quantity);
  public boolean isGreaterThan(Money);
  public int compareTo(Money);
  private static java.math.BigDecimal withTwoDecimals(java.math.BigDecimal);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.math.BigDecimal amount();
  public int compareTo(java.lang.Object);
  static {};
}
public class Order {
  private final java.lang.String id;
  private final java.lang.String customerId;
  private final java.util.List<OrderItem> items;
  private final java.time.LocalDateTime createdAt;
  private OrderStatus status;
  private Address shippingAddress;
  private final java.util.List<Payment> payments;
  private Order(java.lang.String, java.util.List<OrderItem>);
  public static Order fromCart(Cart);
  public void chooseShippingAddress(Address);
  public Money totalAmount();
  public boolean canBePaid();
  public void recordPayment(Payment);
  public boolean isPaid();
  public boolean belongsTo(java.lang.String);
  public boolean containsProduct(java.lang.String);
  public java.lang.String getId();
  public java.lang.String getCustomerId();
  public java.util.List<OrderItem> getItems();
  public OrderStatus getStatus();
  public java.util.Optional<Address> getShippingAddress();
  public java.util.List<Payment> getPayments();
  public java.time.LocalDateTime getCreatedAt();
  private void requirePayable();
  private static void requireAvailable(CartItem);
}
public final class OrderItem extends java.lang.Record {
  private final java.lang.String productId;
  private final java.lang.String productName;
  private final Money unitPrice;
  private final Quantity quantity;
  public OrderItem(java.lang.String, java.lang.String, Money, Quantity);
  public static OrderItem from(CartItem);
  public Money lineTotal();
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String productId();
  public java.lang.String productName();
  public Money unitPrice();
  public Quantity quantity();
}
public final class OrderStatus extends java.lang.Enum<OrderStatus> {
  public static final OrderStatus PENDING_PAYMENT;
  public static final OrderStatus PAID;
  private static final OrderStatus[] $VALUES;
  public static OrderStatus[] values();
  public static OrderStatus valueOf(java.lang.String);
  private OrderStatus();
  private static OrderStatus[] $values();
  static {};
}
public class Payment {
  private final java.lang.String id;
  private final java.lang.String orderId;
  private final Money amount;
  private final PaymentStatus status;
  private final java.lang.String transactionRef;
  private final java.time.LocalDateTime paidAt;
  public Payment(java.lang.String, Money, PaymentStatus, java.lang.String);
  public boolean isSuccessful();
  public java.lang.String getId();
  public java.lang.String getOrderId();
  public Money getAmount();
  public PaymentStatus getStatus();
  public java.lang.String getTransactionRef();
  public java.time.LocalDateTime getPaidAt();
}
public final class PaymentResult extends java.lang.Record {
  private final boolean successful;
  private final Money paidAmount;
  private final java.lang.String transactionRef;
  public PaymentResult(boolean, Money, java.lang.String);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public boolean successful();
  public Money paidAmount();
  public java.lang.String transactionRef();
}
public final class PaymentStatus extends java.lang.Enum<PaymentStatus> {
  public static final PaymentStatus SUCCESSFUL;
  public static final PaymentStatus FAILED;
  private static final PaymentStatus[] $VALUES;
  public static PaymentStatus[] values();
  public static PaymentStatus valueOf(java.lang.String);
  private PaymentStatus();
  private static PaymentStatus[] $values();
  static {};
}
public final class PhoneNumber extends java.lang.Record {
  private final java.lang.String value;
  private static final java.util.regex.Pattern PHONE_PATTERN;
  public PhoneNumber(java.lang.String);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String value();
  static {};
}
public class Product {
  private static final double NO_RATING;
  private final java.lang.String id;
  private java.lang.String name;
  private java.lang.String description;
  private java.lang.String brand;
  private Money price;
  private int stock;
  private Category category;
  private java.util.List<java.lang.String> imageUrls;
  private boolean active;
  private final java.time.LocalDateTime createdAt;
  private int soldCount;
  private final java.util.Map<java.lang.String, Rating> ratingsByCustomer;
  public Product(ProductDetails, int);
  public void updateDetails(ProductDetails);
  public void changeStock(int);
  public void sell(Quantity);
  public boolean hasStockFor(Quantity);
  public boolean isPurchasable();
  public void deactivate();
  public void activate();
  public void addRating(java.lang.String, Rating);
  public double averageRating();
  public boolean matchesSearch(java.lang.String);
  public boolean matches(ProductFilter);
  public java.lang.String getId();
  public java.lang.String getName();
  public java.lang.String getDescription();
  public java.lang.String getBrand();
  public Money getPrice();
  public int getStock();
  public Category getCategory();
  public java.util.List<java.lang.String> getImageUrls();
  public boolean isActive();
  public java.time.LocalDateTime getCreatedAt();
  public int getSoldCount();
  public int getRatingCount();
  private void applyDetails(ProductDetails);
  private void requirePurchasable();
  private boolean matchesCategory(java.lang.String);
  private boolean matchesPriceRange(Money, Money);
  private boolean matchesBrand(java.lang.String);
  private boolean matchesMinRating(Rating);
  private static boolean containsIgnoringCase(java.lang.String, java.lang.String);
}
public final class ProductDetails extends java.lang.Record {
  private final java.lang.String name;
  private final java.lang.String description;
  private final java.lang.String brand;
  private final Money price;
  private final Category category;
  private final java.util.List<java.lang.String> imageUrls;
  public ProductDetails(java.lang.String, java.lang.String, java.lang.String, Money, Category, java.util.List<java.lang.String>);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String name();
  public java.lang.String description();
  public java.lang.String brand();
  public Money price();
  public Category category();
  public java.util.List<java.lang.String> imageUrls();
}
public final class ProductFilter extends java.lang.Record {
  private final java.lang.String categoryId;
  private final Money minPrice;
  private final Money maxPrice;
  private final java.lang.String brand;
  private final Rating minRating;
  private final boolean inStockOnly;
  public ProductFilter(java.lang.String, Money, Money, java.lang.String, Rating, boolean);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String categoryId();
  public Money minPrice();
  public Money maxPrice();
  public java.lang.String brand();
  public Rating minRating();
  public boolean inStockOnly();
}
public final class ProductSortType extends java.lang.Enum<ProductSortType> {
  public static final ProductSortType CHEAPEST;
  public static final ProductSortType MOST_EXPENSIVE;
  public static final ProductSortType NEWEST;
  public static final ProductSortType MOST_POPULAR;
  public static final ProductSortType TOP_RATED;
  private static final ProductSortType[] $VALUES;
  public static ProductSortType[] values();
  public static ProductSortType valueOf(java.lang.String);
  private ProductSortType();
  public java.util.Comparator<Product> comparator();
  private static ProductSortType[] $values();
  static {};
}
public final class Quantity extends java.lang.Record {
  private final int value;
  public Quantity(int);
  public Quantity plus(Quantity);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public int value();
}
public final class Rating extends java.lang.Record {
  private final int value;
  public static final int MIN;
  public static final int MAX;
  public Rating(int);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public int value();
}
public class Review {
  public static final int MAX_TEXT_LENGTH;
  private final java.lang.String id;
  private final java.lang.String productId;
  private final java.lang.String authorId;
  private final java.lang.String text;
  private final java.time.LocalDateTime createdAt;
  public Review(java.lang.String, java.lang.String, java.lang.String);
  public java.lang.String getId();
  public java.lang.String getProductId();
  public java.lang.String getAuthorId();
  public java.lang.String getText();
  public java.time.LocalDateTime getCreatedAt();
}
public final class StockChange extends java.lang.Record {
  private final java.lang.String productId;
  private final int delta;
  private final int stockAfter;
  private final java.lang.String changedBy;
  private final java.time.LocalDateTime changedAt;
  public StockChange(java.lang.String, int, int, java.lang.String, java.time.LocalDateTime);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public java.lang.String productId();
  public int delta();
  public int stockAfter();
  public java.lang.String changedBy();
  public java.time.LocalDateTime changedAt();
}
public class User {
  private final java.lang.String id;
  private Email email;
  private PhoneNumber phone;
  private java.lang.String passwordHash;
  private final UserRole role;
  private final java.time.LocalDateTime createdAt;
  private final java.util.Map<java.lang.String, Address> addresses;
  private java.lang.String defaultAddressId;
  public User(Email, PhoneNumber, java.lang.String, UserRole);
  public boolean matchesPasswordHash(java.lang.String);
  public void changePasswordHash(java.lang.String);
  public void updateContactInfo(Email, PhoneNumber);
  public java.lang.String addAddress(Address);
  public void updateAddress(java.lang.String, Address);
  public void removeAddress(java.lang.String);
  public void markAddressAsDefault(java.lang.String);
  public Address getAddress(java.lang.String);
  public java.util.Map<java.lang.String, Address> getAddresses();
  public java.util.Optional<java.lang.String> getDefaultAddressId();
  public boolean isAdmin();
  public java.lang.String getId();
  public java.util.Optional<Email> getEmail();
  public java.util.Optional<PhoneNumber> getPhone();
  public UserRole getRole();
  public java.time.LocalDateTime getCreatedAt();
  private static void requireContact(Email, PhoneNumber);
  private static void requirePasswordHash(java.lang.String);
  private static void requireAddress(Address);
  private void requireExistingAddress(java.lang.String);
}
public final class UserRole extends java.lang.Enum<UserRole> {
  public static final UserRole CUSTOMER;
  public static final UserRole ADMIN;
  private static final UserRole[] $VALUES;
  public static UserRole[] values();
  public static UserRole valueOf(java.lang.String);
  private UserRole();
  private static UserRole[] $values();
  static {};
}
```

### Service

```text
public class AuthService {
  private static final java.lang.String INVALID_LOGIN_MESSAGE;
  private final UserService userService;
  private final PasswordHasher passwordHasher;
  private User currentUser;
  public AuthService(UserService, PasswordHasher);
  public User login(java.lang.String, java.lang.String);
  public void logout();
  public java.util.Optional<User> getCurrentUser();
  public User requireLoggedIn();
  public User requireAdmin();
}
public class CartService {
  private final ProductService productService;
  private final java.util.Map<java.lang.String, Cart> carts;
  public CartService(ProductService);
  public Cart getCart(java.lang.String);
  public void addToCart(java.lang.String, java.lang.String, Quantity);
  public void changeQuantity(java.lang.String, java.lang.String, Quantity);
  public void removeFromCart(java.lang.String, java.lang.String);
  public void clearCart(java.lang.String);
}
public class CategoryService {
  private final java.util.Map<java.lang.String, Category> categories;
  public CategoryService();
  public Category createCategory(java.lang.String);
  public java.util.List<Category> listActiveCategories();
  public Category getActiveCategory(java.lang.String);
}
public class InventoryService {
  private final ProductService productService;
  private final java.util.List<StockChange> stockHistory;
  public InventoryService(ProductService);
  public StockChange changeStock(User, java.lang.String, int);
  public java.util.List<StockChange> getStockHistory(User);
  private static void requireAdmin(User);
}
public interface NotificationSender {
  public abstract void send(java.lang.String, java.lang.String);
}
public class OrderPaymentService {
  private final OrderService orderService;
  private final ProductService productService;
  private final PaymentService paymentService;
  public OrderPaymentService(OrderService, ProductService, PaymentService);
  public Payment payOrder(java.lang.String, java.lang.String);
  private static void requirePayable(Order);
  private void requireStillAvailable(OrderItem);
  private void sellItem(OrderItem);
}
public class OrderService {
  private final CartService cartService;
  private final UserService userService;
  private final java.util.Map<java.lang.String, Order> orders;
  public OrderService(CartService, UserService);
  public Order checkout(java.lang.String);
  public void chooseShippingAddress(java.lang.String, java.lang.String, java.lang.String);
  public Order getCustomerOrder(java.lang.String, java.lang.String);
  public java.util.List<Order> listCustomerOrders(java.lang.String);
  public java.util.List<Order> listAllOrders(User, OrderStatus);
  public boolean hasPurchased(java.lang.String, java.lang.String);
  private static java.util.Comparator<Order> newestFirst();
}
public class PasswordHasher {
  private static final java.lang.String ALGORITHM;
  public PasswordHasher();
  public java.lang.String hash(java.lang.String);
  private static java.security.MessageDigest newDigest();
}
public class PasswordResetService {
  private static final int RESET_CODE_BOUND;
  private static final java.lang.String RESET_CODE_FORMAT;
  private final UserService userService;
  private final NotificationSender notificationSender;
  private final java.security.SecureRandom random;
  private final java.util.Map<java.lang.String, java.lang.String> resetCodes;
  public PasswordResetService(UserService, NotificationSender);
  public void requestPasswordReset(java.lang.String);
  public void resetPassword(java.lang.String, java.lang.String, java.lang.String);
  private User findRegisteredUser(java.lang.String);
}
public interface PaymentGateway {
  public abstract PaymentResult charge(java.lang.String, Money);
}
public class PaymentService {
  private final PaymentGateway paymentGateway;
  public PaymentService(PaymentGateway);
  public Payment pay(Order);
}
public class ProductService {
  public static final int MAX_QUERY_LENGTH;
  private final CategoryService categoryService;
  private final java.util.Map<java.lang.String, Product> products;
  public ProductService(CategoryService);
  public java.util.List<Product> listActiveProducts();
  public Product getActiveProduct(java.lang.String);
  public Product getProduct(java.lang.String);
  public java.util.List<Product> search(java.lang.String);
  public java.util.List<Product> filter(ProductFilter);
  public java.util.List<Product> sort(java.util.List<Product>, ProductSortType);
  public java.util.List<Product> listByCategory(java.lang.String);
  public Product createProduct(User, ProductDetails, int);
  public void updateProduct(User, java.lang.String, ProductDetails);
  public java.util.List<Product> listAllProducts(User);
  public void deactivateProduct(User, java.lang.String);
  private void requireAdmin(User);
  private void requireActiveCategory(ProductDetails);
}
public class ReviewService {
  private final ProductService productService;
  private final OrderService orderService;
  private final java.util.Map<java.lang.String, Review> reviews;
  public ReviewService(ProductService, OrderService);
  public Review submitReview(java.lang.String, java.lang.String, java.lang.String);
  public void rateProduct(java.lang.String, java.lang.String, Rating);
  public java.util.List<Review> listReviews(java.lang.String);
  private void requirePurchased(java.lang.String, java.lang.String);
}
public class SimulatedPaymentGateway implements PaymentGateway {
  private static final double MIN_RATE;
  private static final double MAX_RATE;
  private static final java.lang.String TRANSACTION_PREFIX;
  private final java.util.Random random;
  private final double successRate;
  public SimulatedPaymentGateway(java.util.Random, double);
  public PaymentResult charge(java.lang.String, Money);
}
public class UserService {
  public static final int MIN_PASSWORD_LENGTH;
  private static final java.lang.String EMAIL_MARKER;
  private final PasswordHasher passwordHasher;
  private final java.util.Map<java.lang.String, User> users;
  public UserService(PasswordHasher);
  public User registerCustomer(Email, PhoneNumber, java.lang.String);
  public User registerAdmin(Email, java.lang.String);
  public java.util.Optional<User> findByContact(java.lang.String);
  public User getById(java.lang.String);
  public void updateContactInfo(java.lang.String, Email, PhoneNumber);
  public void resetPassword(java.lang.String, java.lang.String);
  public java.lang.String addAddress(java.lang.String, Address);
  public void updateAddress(java.lang.String, java.lang.String, Address);
  public void removeAddress(java.lang.String, java.lang.String);
  public void markAddressAsDefault(java.lang.String, java.lang.String);
  private User register(Email, PhoneNumber, java.lang.String, UserRole);
  private void requireUniqueContact(Email, PhoneNumber, java.lang.String);
  private static void requireValidPassword(java.lang.String);
  private static boolean hasContact(User, java.lang.String);
}
```

### CLI

```text
public class AccountCli {
  private static final java.lang.String NONE;
  private final AuthService authService;
  private final UserService userService;
  private final InputReader inputReader;
  public AccountCli(AuthService, UserService, InputReader);
  public void showProfile();
  public void editContactInfo();
  public void addAddress();
  public void editAddress();
  public void removeAddress();
  private Address readAddress();
  private User currentUser();
  private java.util.Map$Entry<java.lang.String, Address> chooseAddress(User);
  private java.lang.String keepOrReplace(java.lang.String, java.lang.String);
  private boolean askYesNo(java.lang.String);
  private static java.util.List<java.util.Map$Entry<java.lang.String, Address>> sortedAddresses(User);
  private static java.lang.String describe(User, java.util.Map$Entry<java.lang.String, Address>);
}
public class AdminCli {
  private static final java.lang.String IMAGE_URL_SEPARATOR;
  private final AuthService authService;
  private final ProductService productService;
  private final InventoryService inventoryService;
  private final CategoryService categoryService;
  private final OrderService orderService;
  private final InputReader inputReader;
  public AdminCli(AuthService, ProductService, InventoryService, CategoryService, OrderService, InputReader);
  public void showStock();
  public void changeStock();
  public void createProduct();
  public void editProduct();
  public void deactivateProduct();
  public void manageOrders();
  private ProductDetails readProductDetails();
  private Product chooseProduct(java.util.List<Product>);
  private static java.util.List<java.lang.String> splitImageUrls(java.lang.String);
  private static java.lang.String describe(Product);
}
public class AuthCli {
  private final AuthService authService;
  private final PasswordResetService passwordResetService;
  private final UserService userService;
  private final InputReader inputReader;
  public AuthCli(AuthService, PasswordResetService, UserService, InputReader);
  public void register();
  public void login();
  public void logout();
  public void resetPassword();
}
public class CartCli {
  private final AuthService authService;
  private final CartService cartService;
  private final InputReader inputReader;
  public CartCli(AuthService, CartService, InputReader);
  public void showCart();
  public void addToCart(Product);
  public void changeQuantity();
  public void removeItem();
  public void clearCart();
  private java.lang.String customerId();
  private CartItem chooseItem(java.lang.String);
  private static java.lang.String describe(CartItem);
}
public class ConsoleNotificationSender implements NotificationSender {
  public ConsoleNotificationSender();
  public void send(java.lang.String, java.lang.String);
}
public class InputReader {
  private static final int FIRST_CHOICE;
  private final java.util.Scanner scanner;
  public InputReader(java.util.Scanner);
  public java.lang.String readLine(java.lang.String);
  public int readInt(java.lang.String);
  public java.util.Optional<java.lang.String> readOptional(java.lang.String);
  public <T> T readChoice(java.lang.String, java.util.List<T>, java.util.function.Function<T, java.lang.String>);
  public <T> T readListedChoice(java.lang.String, java.util.List<T>);
}
public class MainMenuCli {
  private static final java.lang.String EXIT;
  private static final java.lang.String BACK;
  private final AuthService authService;
  private final InputReader inputReader;
  private final AuthCli authCli;
  private final AccountCli accountCli;
  private final ProductCli productCli;
  private final CartCli cartCli;
  private final OrderCli orderCli;
  private final ReviewCli reviewCli;
  private final AdminCli adminCli;
  public MainMenuCli(AuthService, InputReader, AuthCli, AccountCli, ProductCli, CartCli, OrderCli, ReviewCli, AdminCli);
  public void start();
  private Menu menuForCurrentUser();
  private Menu guestMenu();
  private Menu customerMenu();
  private Menu adminMenu();
  private void openProducts(boolean);
  private Menu productMenu(Product);
  private Menu cartMenu();
  private Menu ordersMenu();
  private Menu accountMenu();
  private Menu addressesMenu();
}
public class Menu {
  private static final int BACK_CHOICE;
  private static final int FIRST_CHOICE;
  private static final java.lang.String CHOICE_PROMPT;
  private static final java.lang.String UNKNOWN_OPTION;
  private static final java.lang.String CONTINUE_PROMPT;
  private final InputReader inputReader;
  private final java.lang.String title;
  private final java.lang.String backLabel;
  private final java.util.List<Menu$Option> options;
  private java.lang.Runnable header;
  private java.util.function.BooleanSupplier openWhile;
  public Menu(InputReader, java.lang.String, java.lang.String);
  public Menu header(java.lang.Runnable);
  public Menu openWhile(java.util.function.BooleanSupplier);
  public Menu action(java.lang.String, java.lang.Runnable);
  public Menu screen(java.lang.String, java.lang.Runnable);
  public boolean run();
  private void show();
  private void runSafely(Menu$Option);
  private void pause();
}
public class OrderCli {
  private final AuthService authService;
  private final OrderService orderService;
  private final OrderPaymentService orderPaymentService;
  private final UserService userService;
  private final AccountCli accountCli;
  private final InputReader inputReader;
  public OrderCli(AuthService, OrderService, OrderPaymentService, UserService, AccountCli, InputReader);
  public void checkout();
  public void payPendingOrder();
  public void listOrders();
  public void showOrderDetails();
  private void chooseAddress(Order);
  private void pay(Order);
  private java.lang.String customerId();
  private static java.lang.String summarize(Order);
}
public class ProductCli {
  private static final java.lang.String RATING_FORMAT;
  private static final java.lang.String NO_PRODUCTS;
  private final ProductService productService;
  private final CategoryService categoryService;
  private final ReviewService reviewService;
  private final InputReader inputReader;
  private java.util.List<Product> shownProducts;
  private java.lang.String shownDescription;
  private java.lang.String emptyMessage;
  private ProductSortType sortType;
  public ProductCli(ProductService, CategoryService, ReviewService, InputReader);
  public void listProducts();
  public void printShownProducts();
  public Product chooseShownProduct();
  public void showProductDetails();
  public void printProductDetails(Product);
  public void search();
  public void filterProducts();
  public void sortProducts();
  public void listCategories();
  public void listCategoryProducts();
  private void show(java.lang.String, java.util.List<Product>, java.lang.String);
  private static java.lang.String summarize(Product);
  private static void printReviews(java.util.List<Review>);
  private Category chooseCategory();
  private boolean askYesNo(java.lang.String);
  private static java.lang.String formatRating(Product);
  private static Rating toRating(java.lang.String);
  private static java.lang.String describe(ProductSortType);
}
public class ReviewCli {
  private final AuthService authService;
  private final ReviewService reviewService;
  private final InputReader inputReader;
  public ReviewCli(AuthService, ReviewService, InputReader);
  public void submitReview(Product);
  public void rateProduct(Product);
  public void listReviews(Product);
}
```

### Main and demo data

```text
final class org.example.DemoData {
  private static final java.lang.String ADMIN_EMAIL;
  private static final java.lang.String ADMIN_PASSWORD;
  private static final java.lang.String CUSTOMER_EMAIL;
  private static final java.lang.String CUSTOMER_PHONE;
  private static final java.lang.String CUSTOMER_PASSWORD;
  private org.example.DemoData();
  static void seed(UserService, CategoryService, ProductService);
  private static void seedCustomer(UserService);
  private static void seedCatalogue(CategoryService, ProductService, User);
}
public class org.example.Main {
  private static final double PAYMENT_SUCCESS_RATE;
  public org.example.Main();
  public static void main(java.lang.String[]);
}
```
