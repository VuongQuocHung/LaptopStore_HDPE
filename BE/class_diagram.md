# Class Diagram - LaptopShop Backend

## 1. Tổng quan kiến trúc

```mermaid
graph TB
    subgraph "Presentation Layer"
        C[Controllers]
    end
    subgraph "Business Layer"
        S[Services]
        M[Mappers]
    end
    subgraph "Data Layer"
        R[Repositories]
        E[Entities]
    end
    subgraph "Security Layer"
        SEC[Security]
    end
    subgraph "Transfer Objects"
        D[DTOs]
    end

    C --> S
    C --> D
    S --> R
    S --> M
    M --> E
    M --> D
    R --> E
    SEC --> R
    C --> SEC
```

---

## 2. Entity Class Diagram (Quan hệ CSDL)

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -String createdBy
        -LocalDateTime createdAt
        -String updatedBy
        -LocalDateTime updatedAt
    }

    class User {
        -Long id
        -String username
        -String password
        -String email
        -String fullName
        -String phoneNumber
        -String address
        -boolean enabled
        -Role role
        -String resetToken
        -LocalDateTime resetTokenExpiry
        -String verificationToken
        -String provider
        -String providerId
        -String refreshToken
    }

    class Product {
        -Long id
        -String name
        -String description
        -boolean enabled
    }

    class ProductVariant {
        -Long id
        -String sku
        -Double price
        -String color
        -Map specsJson
    }

    class ProductImage {
        -Long id
        -String imageUrl
    }

    class Category {
        -Long id
        -String name
        -String slug
        -String description
        -boolean enabled
    }

    class Brand {
        -Long id
        -String name
        -String logo
        -String description
        -boolean enabled
    }

    class Branch {
        -Long id
        -String name
        -String address
        -String phone
    }

    class Cart {
        -Long id
    }

    class CartItem {
        -Long id
        -Integer quantity
        -Double price
    }

    class Order {
        -Long id
        -OrderStatus status
        -Double totalPrice
        -Double discountAmount
        -PaymentMethod paymentMethod
        -PaymentStatus paymentStatus
    }

    class OrderItem {
        -Long id
        -Integer quantity
        -Double price
    }

    class Payment {
        -Long id
        -Double amount
        -PaymentMethod method
        -PaymentStatus status
        -String transactionId
    }

    class Inventory {
        -InventoryId id
        -Integer quantity
    }

    class InventoryId {
        <<Embeddable>>
        -Long branchId
        -Long variantId
    }

    class InventoryLog {
        -Long id
        -Integer oldQuantity
        -Integer newQuantity
        -String action
    }

    class Voucher {
        -Long id
        -String code
        -DiscountType discountType
        -Double discountValue
        -Double minOrderValue
        -Double maxDiscountValue
        -LocalDateTime startDate
        -LocalDateTime endDate
        -Integer usageLimit
        -Integer usedCount
        -VoucherStatus status
    }

    class Review {
        -Long id
        -Integer rating
        -String content
    }

    class Role {
        <<enumeration>>
        GUEST
        CUSTOMER
        MANAGER
        ADMIN
    }

    class OrderStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        SHIPPING
        DELIVERED
        CANCELLED
        FAILED
    }

    class PaymentMethod {
        <<enumeration>>
        COD
        VNPAY
        MOMO
        ZALOPAY
        STRIPE
    }

    class PaymentStatus {
        <<enumeration>>
        PENDING
        SUCCESS
        FAILED
        CANCELLED
    }

    class DiscountType {
        <<enumeration>>
        PERCENTAGE
        FIXED_AMOUNT
    }

    class VoucherStatus {
        <<enumeration>>
        ACTIVE
        INACTIVE
        EXPIRED
        EXHAUSTED
    }

    BaseEntity <|-- User
    BaseEntity <|-- Product
    BaseEntity <|-- Category
    BaseEntity <|-- Brand
    BaseEntity <|-- Branch
    BaseEntity <|-- Cart
    BaseEntity <|-- CartItem
    BaseEntity <|-- Order
    BaseEntity <|-- Payment
    BaseEntity <|-- InventoryLog
    BaseEntity <|-- Voucher
    BaseEntity <|-- Review

    User "1" --> "0..1" Branch : branch
    User "1" --> "0..*" Order : orders
    User "1" --> "1" Role : role

    Product "0..*" --> "1" Category : category
    Product "0..*" --> "1" Brand : brand
    Product "1" --> "0..*" ProductVariant : variants

    ProductVariant "1" --> "0..*" ProductImage : images
    ProductVariant "1" --> "0..*" Inventory : stocks

    Branch "1" --> "0..*" User : employees
    Branch "1" --> "0..*" Inventory : stocks
    Branch "1" --> "0..*" Order : orders

    Cart "1" --> "1" User : user
    Cart "1" --> "0..*" CartItem : items

    CartItem "0..*" --> "1" ProductVariant : variant

    Order "0..*" --> "1" User : user
    Order "0..*" --> "1" Branch : branch
    Order "0..*" --> "0..1" Voucher : voucher
    Order "1" --> "0..*" OrderItem : items
    Order "1" --> "0..*" Payment : payments

    OrderItem "0..*" --> "1" ProductVariant : variant

    Inventory "0..*" --> "1" Branch : branch
    Inventory "0..*" --> "1" ProductVariant : variant
    Inventory --> InventoryId : id

    InventoryLog "0..*" --> "1" Branch : branch
    InventoryLog "0..*" --> "1" ProductVariant : variant

    Review "0..*" --> "1" User : user
    Review "0..*" --> "1" Product : product

    Voucher "0..*" --> "0..1" User : targetUser
```

---

## 3. DTO Class Diagram

```mermaid
classDiagram
    class UserDTO {
        -Long id
        -String username
        -String email
        -String fullName
        -String phoneNumber
        -String address
        -Role role
        -Long branchId
        -boolean enabled
    }

    class ProductDTO {
        -Long id
        -String name
        -String description
        -Long categoryId
        -String categoryName
        -Long brandId
        -String brandName
        -List~ProductVariantDTO~ variants
        -List~String~ images
    }

    class ProductVariantDTO {
        -Long id
        -String sku
        -Double price
        -String color
        -Map specsJson
        -Integer quantity
        -List~InventoryDTO~ inventories
        -List~ProductImageDTO~ images
    }

    class OrderDTO {
        -Long id
        -Long userId
        -Long branchId
        -String status
        -String paymentMethod
        -String paymentStatus
        -Double totalPrice
        -Double discountAmount
        -String voucherCode
        -LocalDateTime createdAt
        -List~OrderItemDTO~ items
    }

    class OrderItemDTO {
        -Long id
        -Long variantId
        -String productName
        -String sku
        -Integer quantity
        -Double price
    }

    class CartDTO {
        -Long id
        -List~CartItemDTO~ items
        -Double totalPrice
    }

    class CartItemDTO {
        -Long id
        -Long variantId
        -String productName
        -String variantSku
        -Integer quantity
        -Double price
        -Double snapshotPrice
    }

    class VoucherDTO {
        -Long id
        -String code
        -DiscountType discountType
        -Double discountValue
        -Double minOrderValue
        -Double maxDiscountValue
        -LocalDateTime startDate
        -LocalDateTime endDate
        -Integer usageLimit
        -Integer usedCount
        -VoucherStatus status
        -Long targetUserId
    }

    class ReviewDTO {
        -Long id
        -String username
        -String fullName
        -Long productId
        -Integer rating
        -String content
        -LocalDateTime createdAt
    }

    class PaymentDTO {
        -Long id
        -Long orderId
        -Double amount
        -PaymentMethod method
        -PaymentStatus status
        -String transactionId
        -LocalDateTime createdAt
    }

    class BranchDTO {
        -Long id
        -String name
        -String address
        -String phone
    }

    class InventoryDTO {
        -Long branchId
        -String branchName
        -Integer quantity
    }

    class AuthResponse {
        -String token
        -String refreshToken
        -String username
        -String role
    }

    class LoginRequest {
        -String username
        -String password
    }

    class RegisterRequest {
        -String username
        -String email
        -String password
        -String confirmPassword
        -String fullName
        -String phoneNumber
        -String address
    }

    class PageResponseDTO~T~ {
        -List~T~ content
        -int pageNo
        -int pageSize
        -long totalElements
        -int totalPages
        -boolean last
    }

    class DashboardStatsDTO {
        -long totalOrders
        -double totalRevenue
        -long successfulOrders
        -Map revenueByStatus
    }

    ProductDTO "1" *-- "0..*" ProductVariantDTO
    ProductVariantDTO "1" *-- "0..*" InventoryDTO
    ProductVariantDTO "1" *-- "0..*" ProductImageDTO
    OrderDTO "1" *-- "0..*" OrderItemDTO
    CartDTO "1" *-- "0..*" CartItemDTO
```

---

## 4. Controller Layer

```mermaid
classDiagram
    class AuthController {
        +login(LoginRequest) AuthResponse
        +register(RegisterRequest) void
        +refreshToken(RefreshTokenRequest) AuthResponse
        +googleLogin(GoogleLoginRequest) AuthResponse
        +forgotPassword(ForgotPasswordRequest) void
        +resetPassword(ResetPasswordRequest) void
    }

    class PublicProductController {
        +getProducts(filter, page, size) PageResponseDTO
        +getProduct(id) ProductDTO
        +getSuggestions(query) List~String~
        +getBestSellers(limit) List~ProductDTO~
    }

    class PublicCatalogController {
        +getCategories() List~CategoryDTO~
        +getBrands() List~BrandDTO~
    }

    class MeCartController {
        +getCart() CartDTO
        +addToCart(variantId, quantity) CartDTO
        +updateQuantity(cartItemId, quantity) CartDTO
        +removeFromCart(cartItemId) CartDTO
    }

    class MeOrderController {
        +createOrder(OrderRequest) OrderDTO
        +getMyOrders(page, size) PageResponseDTO
        +getMyOrderDetail(orderId) OrderDTO
        +cancelOrder(orderId) void
    }

    class MeProfileController {
        +getProfile() UserDTO
        +updateProfile(UpdateProfileRequest) UserDTO
        +changePassword(ChangePasswordRequest) void
    }

    class MeReviewController {
        +createReview(ReviewDTO) ReviewDTO
        +deleteReview(reviewId) void
    }

    class AdminProductController {
        +getProducts(filter, page, size) PageResponseDTO
        +createProduct(ProductDTO) ProductDTO
        +updateProduct(id, ProductDTO) ProductDTO
        +deleteProduct(id) void
    }

    class AdminOrderController {
        +getAllOrders(filter, page, size) PageResponseDTO
        +getOrderDetail(orderId) OrderDTO
        +updateOrderStatus(orderId, status) void
    }

    class AdminUserController {
        +getUsers(filter, page, size) PageResponseDTO
        +createUser(AdminUserRequest) UserDTO
        +updateUser(id, AdminUserRequest) UserDTO
        +deleteUser(id) void
    }

    class AdminVoucherController {
        +getAllVouchers(page, size) PageResponseDTO
        +createVoucher(VoucherDTO) VoucherDTO
        +updateVoucher(id, VoucherDTO) VoucherDTO
        +deleteVoucher(id) void
    }

    class AdminBranchController {
        +getAllBranches() List~BranchDTO~
        +createBranch(BranchDTO) BranchDTO
        +updateBranch(id, BranchDTO) BranchDTO
        +deleteBranch(id) void
    }

    class AdminInventoryController {
        +updateStock(branchId, variantId, quantity) void
    }

    class ManagerOrderController {
        +getBranchOrders(filter, page, size) PageResponseDTO
        +getBranchOrderDetail(orderId) OrderDTO
        +updateOrderStatus(orderId, status) void
    }

    class ManagerDashboardController {
        +getStats() DashboardStatsDTO
        +getLowStockAlerts() List~LowStockDTO~
    }

    class ManagerInventoryController {
        +updateStock(variantId, quantity) void
    }

    class PaymentController {
        +createPayment(orderId, method) PaymentResponse
        +vnpayCallback(params) redirect
        +momoCallback(params) void
        +zaloPayCallback(body) void
        +stripeSuccess(orderId, sessionId) redirect
    }

    class PublicAiChatController {
        +chat(AiChatRequest) AiChatResponse
    }

    AuthController ..> UserService
    PublicProductController ..> ProductService
    MeCartController ..> CartService
    MeOrderController ..> OrderService
    MeProfileController ..> UserService
    MeReviewController ..> ReviewService
    AdminProductController ..> ProductService
    AdminOrderController ..> OrderService
    AdminUserController ..> UserService
    AdminVoucherController ..> VoucherService
    AdminBranchController ..> BranchService
    AdminInventoryController ..> InventoryService
    ManagerOrderController ..> OrderService
    ManagerDashboardController ..> DashboardService
    ManagerInventoryController ..> InventoryService
    PaymentController ..> PaymentService
    PublicAiChatController ..> AiChatService
```

---

## 5. Service Layer

```mermaid
classDiagram
    class UserService {
        +getProfile(userId) UserDTO
        +updateProfile(userId, req) UserDTO
        +changePassword(userId, req) void
        +getUsers(filter, page, size) PageResponseDTO
        +createUser(req) UserDTO
        +updateUser(userId, req) UserDTO
        +deleteUser(userId) void
        +assignManagerToBranch(userId, branchId) UserDTO
        +toggleUserStatus(userId, enabled) void
        +processForgotPassword(email) void
        +resetPassword(token, newPassword) void
        +getOrCreateUserFromGoogle(email, name) User
    }

    class ProductService {
        +getProducts(filter, page, size, isAdmin) PageResponseDTO
        +getProduct(id) ProductDTO
        +createProduct(dto) ProductDTO
        +updateProduct(id, dto) ProductDTO
        +deleteProduct(id) void
        +getSuggestions(query) List~String~
        +getBestSellingProducts(limit) List~ProductDTO~
    }

    class CartService {
        +getCart(userId) CartDTO
        +addToCart(userId, variantId, qty) CartDTO
        +updateQuantity(userId, cartItemId, qty) CartDTO
        +removeFromCart(userId, cartItemId) CartDTO
        +clearCart(userId) void
    }

    class OrderService {
        +createOrder(req, userId) OrderDTO
        +getAllOrders(filter, page, size) PageResponseDTO
        +updateOrderStatus(orderId, status) void
        +cancelOrder(userId, orderId) void
        +getMyOrderDetail(orderId, userId) OrderDTO
        +getOrderDetail(orderId) OrderDTO
        +getBranchOrderDetail(orderId, branchId) OrderDTO
    }

    class PaymentService {
        +createPaymentUrl(orderId, method, req) String
        +processVnPayCallback(params) void
        +processMomoCallback(params) void
        +processZaloPayCallback(body) void
        +processStripeSuccess(orderId, sessionId) void
    }

    class InventoryService {
        +updateStock(branchId, variantId, qty) void
    }

    class VoucherService {
        +getAllVouchers(page, size) PageResponseDTO
        +createVoucher(dto) VoucherDTO
        +updateVoucher(id, dto) VoucherDTO
        +deleteVoucher(id) void
        +getMyVouchers(userId) List~VoucherDTO~
        +validateVoucher(code, orderValue) Voucher
        +useVoucher(voucher) void
    }

    class ReviewService {
        +createReview(userId, dto) ReviewDTO
        +getProductReviews(productId) List~ReviewDTO~
        +deleteReview(userId, reviewId) void
    }

    class BranchService {
        +getAllBranches() List~BranchDTO~
        +createBranch(dto) BranchDTO
        +updateBranch(id, dto) BranchDTO
        +deleteBranch(id) void
        +checkCartFulfillment(req) List~BranchFulfillmentDTO~
    }

    class DashboardService {
        +getStats(branchId) DashboardStatsDTO
        +getLowStockAlerts(branchId) List~LowStockDTO~
    }

    class AiChatService {
        +chat(AiChatRequest) AiChatResponse
    }

    class EmailService {
        +sendResetPasswordEmail(email, name, token) void
        +sendOrderSuccessEmail(email, orderId, total) void
    }

    UserService ..> UserRepository
    UserService ..> UserMapper
    UserService ..> EmailService
    ProductService ..> ProductRepository
    ProductService ..> ProductMapper
    CartService ..> CartRepository
    CartService ..> CartItemRepository
    OrderService ..> OrderRepository
    OrderService ..> VoucherService
    OrderService ..> CartService
    PaymentService ..> OrderRepository
    PaymentService ..> PaymentRepository
    PaymentService ..> EmailService
    InventoryService ..> InventoryRepository
    VoucherService ..> VoucherRepository
    VoucherService ..> VoucherMapper
    ReviewService ..> ReviewRepository
    BranchService ..> BranchRepository
    BranchService ..> BranchMapper
    DashboardService ..> OrderRepository
    DashboardService ..> InventoryRepository
    AiChatService ..> ProductRepository
```

---

## 6. Security Layer

```mermaid
classDiagram
    class JwtTokenProvider {
        -String jwtSecret
        -long jwtExpirationDate
        -long refreshExpirationDate
        +generateToken(Authentication) String
        +generateToken(String) String
        +generateRefreshToken(Authentication) String
        +generateRefreshToken(String) String
        +getUsername(token) String
        +validateToken(token) boolean
    }

    class JwtAuthenticationFilter {
        -JwtTokenProvider tokenProvider
        -UserDetailsService userDetailsService
        +doFilterInternal(req, res, chain) void
    }

    class UserDetailsServiceImpl {
        -UserRepository userRepository
        +loadUserByUsername(username) UserDetails
    }

    class UserPrincipal {
        -Long id
        -String username
        -String password
        -String email
        -Long branchId
        -boolean enabled
        -Collection authorities
        +create(User) UserPrincipal
    }

    class SecurityUtils {
        +getCurrentUser()$ UserPrincipal
        +getCurrentUserId()$ Long
        +getCurrentBranchId()$ Long
    }

    class GoogleAuthService {
        -String clientId
        +verify(idTokenString) GoogleIdToken
    }

    JwtAuthenticationFilter ..> JwtTokenProvider
    JwtAuthenticationFilter ..> UserDetailsServiceImpl
    UserDetailsServiceImpl ..> UserRepository
    UserDetailsServiceImpl ..> UserPrincipal
    UserPrincipal ..|> UserDetails
    JwtAuthenticationFilter --|> OncePerRequestFilter
```

---

## 7. Mapper Layer

```mermaid
classDiagram
    class UserMapper {
        <<interface>>
        +toDto(User) UserDTO
    }

    class ProductMapper {
        <<interface>>
        +toDto(Product) ProductDTO
        +toDto(ProductVariant) ProductVariantDTO
        +toDto(Inventory) InventoryDTO
        +toDto(ProductImage) ProductImageDTO
        +toEntity(ProductDTO) Product
        +toEntity(ProductVariantDTO) ProductVariant
    }

    class OrderMapper {
        <<interface>>
        +toDto(Order) OrderDTO
    }

    class OrderItemMapper {
        <<interface>>
        +toDto(OrderItem) OrderItemDTO
    }

    class VoucherMapper {
        <<interface>>
        +toDto(Voucher) VoucherDTO
        +toEntity(VoucherDTO) Voucher
    }

    class BranchMapper {
        <<interface>>
        +toDto(Branch) BranchDTO
        +toEntity(BranchDTO) Branch
    }

    class BrandMapper {
        <<interface>>
        +toDto(Brand) BrandDTO
        +toEntity(BrandDTO) Brand
    }

    class CategoryMapper {
        <<interface>>
        +toDto(Category) CategoryDTO
        +toEntity(CategoryDTO) Category
    }

    OrderMapper ..> OrderItemMapper : uses

    UserMapper : Entity ↔ DTO
    ProductMapper : Entity ↔ DTO
    OrderMapper : Entity ↔ DTO
    VoucherMapper : Entity ↔ DTO
    BranchMapper : Entity ↔ DTO
    BrandMapper : Entity ↔ DTO
    CategoryMapper : Entity ↔ DTO
```

---

## 8. Repository Layer

```mermaid
classDiagram
    class UserRepository {
        <<interface>>
        +findByUsername(username) Optional~User~
        +findByEmail(email) Optional~User~
        +findByResetToken(token) Optional~User~
        +existsByUsername(username) boolean
        +existsByEmail(email) boolean
    }

    class ProductRepository {
        <<interface>>
        +findTop10ByNameContainingIgnoreCase(q) List~Product~
    }

    class OrderRepository {
        <<interface>>
        +findByIdAndUserId(orderId, userId) Optional~Order~
        +findByBranchId(branchId) List~Order~
    }

    class CartRepository {
        <<interface>>
        +findByUserId(userId) Optional~Cart~
    }

    class CartItemRepository {
        <<interface>>
        +findByCartIdAndVariantId(cartId, variantId) Optional~CartItem~
        +deleteByVariantId(variantId) void
    }

    class InventoryRepository {
        <<interface>>
        +findByVariantId(variantId) List~Inventory~
        +findByQuantityLessThan(qty) List~Inventory~
        +findByBranchIdAndQuantityLessThan(branchId, qty) List~Inventory~
    }

    class VoucherRepository {
        <<interface>>
        +findByCode(code) Optional~Voucher~
        +findByTargetUserIdOrTargetUserIsNull(userId) List~Voucher~
    }

    class ReviewRepository {
        <<interface>>
        +findByProductId(productId) List~Review~
        +findByUserIdAndProductId(userId, productId) Optional~Review~
    }

    class PaymentRepository {
        <<interface>>
    }

    class BranchRepository {
        <<interface>>
    }

    class BrandRepository {
        <<interface>>
        +findByName(name) Optional~Brand~
    }

    class CategoryRepository {
        <<interface>>
        +findByName(name) Optional~Category~
    }

    class ProductVariantRepository {
        <<interface>>
        +findBySku(sku) Optional~ProductVariant~
    }

    class ProductImageRepository {
        <<interface>>
        +findByVariantId(variantId) List~ProductImage~
    }

    class InventoryLogRepository {
        <<interface>>
        +deleteByVariantId(variantId) void
    }

    class OrderItemRepository {
        <<interface>>
        +findBestSellingProducts(excludeStatuses, pageable) List~Product~
        +deleteByVariantId(variantId) void
    }

    UserRepository ..|> JpaRepository
    ProductRepository ..|> JpaRepository
    OrderRepository ..|> JpaRepository
    CartRepository ..|> JpaRepository
    InventoryRepository ..|> JpaRepository
    VoucherRepository ..|> JpaRepository
    ReviewRepository ..|> JpaRepository
```

---

## 9. Bảng tóm tắt các nhóm lớp

| Nhóm | Lớp tiêu biểu | Vai trò |
|------|---------------|---------|
| **Entity** | User, Product, ProductVariant, Branch, Inventory, Cart, Order, Payment, Voucher, Review, InventoryLog, Category, Brand, ProductImage, OrderItem, CartItem | Biểu diễn dữ liệu nghiệp vụ và ánh xạ CSDL |
| **DTO** | UserDTO, ProductDTO, OrderDTO, CartDTO, VoucherDTO, ReviewDTO, PaymentDTO, BranchDTO, InventoryDTO, AuthResponse, LoginRequest, RegisterRequest, PageResponseDTO, DashboardStatsDTO | Dữ liệu trao đổi giữa frontend và backend |
| **Controller** | AuthController, PublicProductController, MeCartController, MeOrderController, AdminProductController, AdminOrderController, ManagerOrderController, PaymentController, PublicAiChatController | Tiếp nhận request HTTP |
| **Service** | UserService, ProductService, CartService, OrderService, PaymentService, InventoryService, VoucherService, ReviewService, AiChatService, BranchService, DashboardService, EmailService | Xử lý nghiệp vụ |
| **Repository** | UserRepository, ProductRepository, OrderRepository, InventoryRepository, VoucherRepository, ReviewRepository, CartRepository, PaymentRepository, BranchRepository | Truy vấn CSDL (JPA) |
| **Security** | JwtTokenProvider, JwtAuthenticationFilter, UserDetailsServiceImpl, UserPrincipal, SecurityUtils, GoogleAuthService | Xác thực và phân quyền JWT + OAuth2 |
| **Mapper** | UserMapper, ProductMapper, OrderMapper, VoucherMapper, BranchMapper, BrandMapper, CategoryMapper, OrderItemMapper | Chuyển đổi Entity ↔ DTO (MapStruct) |

---

## 10. Quan hệ chính giữa các Entity

| Quan hệ | Kiểu | Mô tả |
|---------|------|-------|
| User → Branch | ManyToOne | Nhân viên/Manager thuộc chi nhánh |
| User → Order | OneToMany | Khách hàng có nhiều đơn hàng |
| Cart → User | OneToOne | Mỗi user có 1 giỏ hàng |
| Cart → CartItem | OneToMany | Giỏ hàng chứa nhiều sản phẩm |
| CartItem → ProductVariant | ManyToOne | Item tham chiếu biến thể SP |
| Product → Category | ManyToOne | SP thuộc 1 danh mục |
| Product → Brand | ManyToOne | SP thuộc 1 thương hiệu |
| Product → ProductVariant | OneToMany | SP có nhiều biến thể |
| ProductVariant → ProductImage | OneToMany | Biến thể có nhiều ảnh |
| ProductVariant → Inventory | OneToMany | Tồn kho theo biến thể-chi nhánh |
| Branch → Inventory | OneToMany | Chi nhánh có nhiều bản ghi tồn kho |
| Branch → Order | OneToMany | Chi nhánh xử lý nhiều đơn hàng |
| Order → User | ManyToOne | Đơn hàng thuộc user |
| Order → Branch | ManyToOne | Đơn hàng thuộc chi nhánh |
| Order → Voucher | ManyToOne | Đơn hàng áp dụng voucher |
| Order → OrderItem | OneToMany | Đơn hàng gồm nhiều sản phẩm |
| Order → Payment | OneToMany | Đơn hàng có nhiều lần thanh toán |
| OrderItem → ProductVariant | ManyToOne | Chi tiết đơn tham chiếu biến thể |
| Review → User | ManyToOne | Đánh giá do user viết |
| Review → Product | ManyToOne | Đánh giá cho sản phẩm |
| Voucher → User | ManyToOne | Voucher dành riêng cho user (nullable) |
| Inventory (branchId, variantId) | Composite PK | Tồn kho = chi nhánh + biến thể |
