// java
package modular.prosperity.constant.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.segments.MergeSegments;
import com.baomidou.mybatisplus.core.conditions.SharedString;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 简化版的 LambdaQueryWrapper，自动忽略空值条件，便于链式调用
 */
public class MyLambdaQueryWrapper<T> extends LambdaQueryWrapper<T> {

    public MyLambdaQueryWrapper() {
        super();
    }

    public MyLambdaQueryWrapper(T entity) {
        super();
        this.setEntity(entity);
    }

    public MyLambdaQueryWrapper(Class<T> entityClass) {
        super();
        this.setEntityClass(entityClass);
    }

    // 新增：接收父类状态的构造器，供 MyQueryWrapper.myLambda() 使用（不含 paramAlias）
    public MyLambdaQueryWrapper(T entity, Class<T> entityClass, AtomicInteger paramNameSeq,
                                Map<String, Object> paramNameValuePairs, MergeSegments mergeSegments,
                                SharedString lastSql, SharedString sqlComment, SharedString sqlFirst) {
        super.setEntity(entity);
        super.setEntityClass(entityClass);
        this.paramNameSeq = paramNameSeq;
        this.paramNameValuePairs = paramNameValuePairs;
        this.expression = mergeSegments;
        this.lastSql = lastSql;
        this.sqlComment = sqlComment;
        this.sqlFirst = sqlFirst;
    }

    public MyLambdaQueryWrapper<T> eq(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.eq(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> ne(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.ne(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> gt(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.gt(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> ge(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.ge(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> lt(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.lt(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> le(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.le(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> between(SFunction<T, ?> column, Object val1, Object val2) {
        return (MyLambdaQueryWrapper<T>) super.between(isNotEmpty(val1) && isNotEmpty(val2), column, val1, val2);
    }

    public MyLambdaQueryWrapper<T> notBetween(SFunction<T, ?> column, Object val1, Object val2) {
        return (MyLambdaQueryWrapper<T>) super.notBetween(isNotEmpty(val1) && isNotEmpty(val2), column, val1, val2);
    }

    public MyLambdaQueryWrapper<T> like(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.like(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> notLike(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.notLike(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> likeLeft(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.likeLeft(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> likeRight(SFunction<T, ?> column, Object val) {
        return (MyLambdaQueryWrapper<T>) super.likeRight(isNotEmpty(val), column, val);
    }

    public MyLambdaQueryWrapper<T> in(SFunction<T, ?> column, Collection<?> coll) {
        return (MyLambdaQueryWrapper<T>) super.in(collIsNotEmpty(coll), column, coll);
    }

    public MyLambdaQueryWrapper<T> in(SFunction<T, ?> column, Object... values) {
        return (MyLambdaQueryWrapper<T>) super.in(isNotEmpty(values), column, values);
    }

    public MyLambdaQueryWrapper<T> notIn(SFunction<T, ?> column, Collection<?> coll) {
        return (MyLambdaQueryWrapper<T>) super.notIn(collIsNotEmpty(coll), column, coll);
    }

    public MyLambdaQueryWrapper<T> notIn(SFunction<T, ?> column, Object... value) {
        return (MyLambdaQueryWrapper<T>) super.notIn(isNotEmpty(value), column, value);
    }

    public MyLambdaQueryWrapper<T> inSql(SFunction<T, ?> column, String inValue) {
        return (MyLambdaQueryWrapper<T>) super.inSql(isNotEmpty(inValue), column, inValue);
    }

    public MyLambdaQueryWrapper<T> notInSql(SFunction<T, ?> column, String inValue) {
        return (MyLambdaQueryWrapper<T>) super.notInSql(isNotEmpty(inValue), column, inValue);
    }

    /**
     * 兼容接收 List 的升序排序，内部转换为可变参数调用父类方法
     */
    public MyLambdaQueryWrapper<T> orderByAsc(List<SFunction<T, ?>> columns) {
        if (columns == null || columns.isEmpty()) {
            return this;
        }
        @SuppressWarnings("unchecked")
        SFunction<T, ?>[] arr = (SFunction<T, ?>[]) columns.toArray(new SFunction[0]);
        return (MyLambdaQueryWrapper<T>) super.orderByAsc(true, arr);
    }

    public MyLambdaQueryWrapper<T> having(String sqlHaving, Object... params) {
        return (MyLambdaQueryWrapper<T>) super.having(isNotEmpty((Object[]) params), sqlHaving, params);
    }

    // 判断对象是不是非空（null 或 空串视为空）
    private boolean isNotEmpty(Object... val) {
        if (val == null || val.length == 0) {
            return false;
        }
        for (Object obj : val) {
            if (obj == null) {
                return false;
            }
            if (obj instanceof String && ((String) obj).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // 判断集合是否不为空
    private boolean collIsNotEmpty(@Nullable Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }
}
