package modular.prosperity.controller.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.entity.otherFunctions.Points;
import modular.prosperity.service.otherFunctions.IPointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/points")
@Api(tags = {"积分"})
public class PointsController {

    @Autowired
    private IPointsService pointsService;

    @GetMapping("/total")
    @ApiOperation("查看我的总积分")
    @RequiresRole(0)
    public R<Integer> total() {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        Integer total = pointsService.getTotalPoints(userId);
        return R.ok(total);
    }

    @PostMapping("/records")
    @ApiOperation("积分明细（分页）")
    @RequiresRole(0)
    public R<PageBaseReturnParam<Points>> records(@RequestBody(required=false) PageBaseSearchParam param) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (param == null) {
            param = new PageBaseSearchParam();
        }
        Page<Points> page = pointsService.getUserPointsRecords(userId, param);
        return R.page(PageBaseReturnParam.ok(page));
    }
}
