## Table `user-accounts`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `email_address` | `varchar` |  Unique |
| `password_hash` | `varchar` |  |
| `full_name` | `varchar` |  |
| `created_at` | `timestamp` |  Nullable |~~~~
| `created_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `is_active` | `bool` |  |
| `phone_number` | `numeric` |  |
| `avatar_url` | `varchar` |  Nullable |

## Table `roles`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `int8` | Primary Identity |
| `role-name` | `varchar` |  Unique |
| `description` | `varchar` |  Nullable |
| `created-at` | `timestamp` |  Nullable |
| `created-by` | `varchar` |  Nullable |
| `updated-at` | `timestamp` |  Nullable |
| `updated-by` | `varchar` |  Nullable |
| `is-active` | `bool` |  |

## Table `food-categories`

categories for food item

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `int8` | Primary Identity |
| `category_name` | `varchar` |  Unique |
| `description` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `created_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `is_active` | `bool` |  |
| `icon` | `varchar` |  Nullable |

## Table `food-listings`

list of food that can be bought by consumer and listed by vendors

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `vendor_id` | `uuid` |  |
| `category_id` | `int8` |  Nullable |
| `title` | `text` |  Nullable |
| `description` | `varchar` |  Nullable |
| `picture_ref` | `varchar` |  Nullable |
| `original_price` | `float8` |  Nullable |
| `is_discounted` | `bool` |  Nullable |
| `discount_percentage` | `float8` |  Nullable |
| `quantity` | `int8` |  Nullable |
| `longhitude` | `varchar` |  Nullable |
| `latitude` | `varchar` |  Nullable |
| `loc_summary` | `varchar` |  Nullable |
| `created_by` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `expires_at` | `timestamptz` |  Nullable |

## Table `orders`

orders lists

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `listing_id` | `uuid` |  |
| `consumer_id` | `uuid` |  |
| `order_status` | `varchar` |  |
| `quantity` | `numeric` |  |
| `total_price` | `float8` |  |
| `qr_code` | `varchar` |  Nullable |
| `pickup_time` | `timestamp` |  |
| `delivery_time` | `timestamp` |  |
| `created_by` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `is_active` | `bool` |  |

## Table `shelters`

donate food to shelters

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `organizer_id` | `uuid` |  Nullable |
| `shelter_name` | `varchar` |  Nullable |
| `contact_person` | `varchar` |  Nullable |
| `contact_address` | `varchar` |  Nullable |
| `address` | `varchar` |  Nullable |
| `latitude` | `varchar` |  Nullable |
| `longhitude` | `varchar` |  Nullable |
| `created_by` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `is_verified` | `bool` |  Nullable |
| `inventory_status` | `varchar` |  Nullable |

## Table `roles-user-accounts`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `role_id` | `int8` |  |
| `account_id` | `uuid` |  |
| `created_by` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `is_active` | `bool` |  |

## Table `donations`

donated foods

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `int8` | Primary Identity |
| `listing_id` | `uuid` |  |
| `shelter_id` | `uuid` |  Nullable |
| `donation_status` | `varchar` |  Nullable |

## Table `notifications`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `recipient_id` | `uuid` |  |
| `title` | `varchar` |  |
| `body` | `varchar` |  |
| `type` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |

## Table `reviews`

review orders

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `int8` | Primary Identity |
| `order_id` | `uuid` |  |
| `reviewer_id` | `uuid` |  |
| `vendor_id` | `uuid` |  |
| `rating` | `float8` |  |
| `comment` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  |

## Table `farms`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `farmer_id` | `uuid` |  Nullable |
| `farm_name` | `varchar` |  |
| `address` | `varchar` |  Nullable |
| `latitude` | `varchar` |  Nullable |
| `longitude` | `varchar` |  Nullable |
| `is_verified` | `bool` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `created_by` | `varchar` |  Nullable |
| `updated_at` | `timestamp` |  Nullable |
| `updated_by` | `varchar` |  Nullable |
| `is_active` | `bool` |  Nullable |

## Table `verification_documents`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `account_id` | `uuid` |  Nullable |
| `entity_type` | `varchar` |  |
| `entity_id` | `uuid` |  |
| `document_url` | `varchar` |  |
| `document_type` | `varchar` |  |
| `status` | `varchar` |  Nullable |
| `created_at` | `timestamp` |  Nullable |
| `reviewed_by` | `uuid` |  Nullable |
| `reviewed_at` | `timestamp` |  Nullable |

