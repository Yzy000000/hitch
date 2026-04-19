package com.yzy.hitch.stroke.handler.valuation;
/**
 * 油费（里程费）装饰器
 * 装饰者模式中的具体装饰器，添加里程费和燃油附加费
 */
public class FuelCostValuation implements Valuation {

    private Valuation valuation;
    // 燃油附加费：1元
    private static final float FUEL_COST = 1.0f;

    public FuelCostValuation(Valuation valuation) {
        this.valuation = valuation;
    }

    @Override
    public float calculation(float km) {
        // 基础费用（通过被装饰对象计算）
        float baseFare = 0f;
        if (valuation != null) {
            baseFare = valuation.calculation(km);
        }

        // 加上燃油附加费
        return baseFare + FUEL_COST;
    }

    }

