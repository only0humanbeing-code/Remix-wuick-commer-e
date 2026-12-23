package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.model.ProductVariant
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY is_featured DESC, name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY is_featured DESC, name ASC")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE category_id = :categoryId ORDER BY is_featured DESC, name ASC")
    fun observeByCategory(categoryId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE brand_id = :brandId ORDER BY is_featured DESC, name ASC")
    fun observeByBrand(brandId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE is_featured = 1 ORDER BY rating DESC, name ASC")
    fun observeFeatured(): Flow<List<ProductEntity>>

    @Query(
        "SELECT * FROM products " +
            "WHERE name LIKE '%' || :query || '%' " +
            "OR description LIKE '%' || :query || '%' " +
            "OR article_no LIKE '%' || :query || '%' " +
            "OR hsn_code LIKE '%' || :query || '%' " +
            "ORDER BY is_featured DESC, rating DESC"
    )
    fun search(query: String): Flow<List<ProductEntity>>

    @Transaction
    @Query("SELECT * FROM products ORDER BY is_featured DESC, name ASC")
    fun observeAllWithDetails(): Flow<List<ProductWithDetails>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(item: ProductEntity): Long

    @Update
    suspend fun update(item: ProductEntity)

    /**
     * Non-destructive upsert: performs INSERT IGNORE, falling back to in-place UPDATE.
     * Avoids SQLite INSERT OR REPLACE which triggers ON DELETE CASCADE on cart_items.
     */
    @Transaction
    suspend fun upsertSafe(item: ProductEntity) {
        if (insertIgnore(item) == -1L) {
            update(item)
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ProductEntity)

    @Query("UPDATE products SET shop_category = :shopCategory, sub_category = :subCategory WHERE id = :id")
    suspend fun updateTaxonomy(id: String, shopCategory: String, subCategory: String)

    @Query(
        "UPDATE products SET " +
            "name = :name, " +
            "description = :description, " +
            "image_key = :imageKey, " +
            "brand_id = :brandId, " +
            "sub_brand = :subBrand, " +
            "shop_category = :shopCategory, " +
            "sub_category = :subCategory, " +
            "is_featured = :isFeatured, " +
            "gst_percent = :gstPercent, " +
            "cess_percent = :cessPercent " +
            "WHERE id = :id"
    )
    suspend fun updateCatalogMetadata(
        id: String,
        name: String,
        description: String,
        imageKey: String,
        brandId: String,
        subBrand: String,
        shopCategory: String,
        subCategory: String,
        isFeatured: Boolean,
        gstPercent: Double,
        cessPercent: Double
    )

    @Query("UPDATE products SET variants_json = :variants WHERE id = :id")
    suspend fun updateVariants(id: String, variants: List<ProductVariant>)

    @Query("DELETE FROM products WHERE SUBSTR(id, 1, 4) != 'art_' AND SUBSTR(id, 1, 7) != 'custom_'")
    suspend fun deleteLegacySampleProducts()

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)
}
