package com.near_reality.scripts.shops

import com.near_reality.scripts.Script
import com.zenyte.game.model.shop.*
import com.zenyte.plugins.InitPlugin

/**
 * @author Jire
 */
abstract class ShopScript : Script, InitPlugin {

    operator fun String.invoke(
        uid: Int = JsonShop.INVALID_SHOP_UID,
        currency: ShopCurrency = ShopCurrency.COINS,
        policy: ShopPolicy = ShopPolicy.STOCK_ONLY,
        sellMultiplier: Double = Shop.DEFAULT_SELL_MULTIPLIER,
        discount: ShopDiscount = ShopDiscount.NONE,
        build: ShopBuilder.() -> Unit
    ) {
        val builder = ShopBuilder(this, uid, currency, policy, sellMultiplier, discount)
        builder.build()

        val jsonShop = builder.toJsonShop()
        Shop.shops[this] = Shop(jsonShop, false)
        Shop.ironmanShops[this] = Shop(jsonShop, true)
    }

    operator fun String.invoke(
        currency: ShopCurrency = ShopCurrency.COINS,
        policy: ShopPolicy = ShopPolicy.STOCK_ONLY,
        sellMultiplier: Double = Shop.DEFAULT_SELL_MULTIPLIER,
        discount: ShopDiscount = ShopDiscount.NONE,
        build: ShopBuilder.() -> Unit
    ) = invoke(JsonShop.INVALID_SHOP_UID, currency, policy, sellMultiplier, discount, build)

    operator fun String.invoke(
        uid: Int = JsonShop.INVALID_SHOP_UID,
        policy: ShopPolicy = ShopPolicy.STOCK_ONLY,
        sellMultiplier: Double = Shop.DEFAULT_SELL_MULTIPLIER,
        discount: ShopDiscount = ShopDiscount.NONE,
        build: ShopBuilder.() -> Unit
    ) = invoke(uid, ShopCurrency.COINS, policy, sellMultiplier, discount, build)

}
