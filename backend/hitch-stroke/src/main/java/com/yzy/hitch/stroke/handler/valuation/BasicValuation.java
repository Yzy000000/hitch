package com.yzy.hitch.stroke.handler.valuation;
/**
 * 基础计费组件
 * 装饰者模式中的具体组件或抽象装饰器
 */
public class BasicValuation implements Valuation {
    private Valuation valuation;

    public BasicValuation(Valuation valuation){
        this.valuation = valuation;
    }

    @Override
    public float calculation(float km) {
        // 基础计费：每公里2.3元
        // 如果被装饰对象存在，则先调用被装饰对象的计算
        if (valuation != null) {
            return valuation.calculation(km);
        }
        // 如果没有被装饰对象，直接计算基础费用
        return km * 2.3f;
    }
    }


