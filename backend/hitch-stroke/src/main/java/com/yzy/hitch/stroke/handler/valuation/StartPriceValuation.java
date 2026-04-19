package com.yzy.hitch.stroke.handler.valuation;
/**
 * 起步价装饰器
 * 装饰者模式中的具体装饰器，添加起步价费用
 */
public class StartPriceValuation implements Valuation {
    private Valuation valuation;
    // 起步价：13元
    private static final float START_PRICE = 13.0f;
    // 起步里程：3公里
    private static final float START_DISTANCE = 3.0f;


    public StartPriceValuation(Valuation valuation) {
        this.valuation = valuation;
    }

    @Override
    public float calculation(float km) {
        // 3公里以内，直接返回起步价
        if (km <= START_DISTANCE) {
            return START_PRICE;
        }

        // 3公里以上：起步价13元 + 超出部分的计费
        float baseFare = START_PRICE;
        if (valuation != null) {
            // 计算超出3公里的部分
            float extraKm = km - START_DISTANCE;
            float extraFare = valuation.calculation(extraKm);
            return baseFare + extraFare;
        }

        return baseFare;
    }
    }


