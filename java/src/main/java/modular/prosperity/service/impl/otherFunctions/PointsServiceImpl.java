package modular.prosperity.service.impl.otherFunctions;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.entity.otherFunctions.Points;
import modular.prosperity.mapper.otherFunctions.PointsMapper;
import modular.prosperity.service.otherFunctions.IPointsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointsServiceImpl extends ServiceImpl<PointsMapper, Points> implements IPointsService {

    @Override
    public void addPoints(Long userId, Integer amount, String source) {
        Points points = new Points();
        points.setUserId(userId);
        points.setAmount(amount);
        points.setSource(source);
        points.setCreatedAt(LocalDateTime.now());
        this.save(points);
    }

    @Override
    public Integer getTotalPoints(Long userId) {
        LambdaQueryWrapper<Points> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Points::getUserId, userId);
        List<Points> records = this.list(wrapper);
        return records.stream().mapToInt(Points::getAmount).sum();
    }

    @Override
    public Page<Points> getUserPointsRecords(Long userId, PageBaseSearchParam param) {
        LambdaQueryWrapper<Points> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Points::getUserId, userId)
                .orderByDesc(Points::getCreatedAt);
        return this.page(new Page<>(param.getCurrent(), param.getSize()), wrapper);
    }
}
