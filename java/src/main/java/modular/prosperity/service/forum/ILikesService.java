package modular.prosperity.service.forum;

import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.forum.Likes;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface ILikesService extends IService<Likes> {

    R<String> like(Long postId, Long userId);

    R<String> unlike(Long postId, Long userId);

}
