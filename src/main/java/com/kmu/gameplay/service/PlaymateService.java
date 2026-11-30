package com.kmu.gameplay.service;

import com.kmu.gameplay.dao.PlaymateDao;
import com.kmu.gameplay.entity.Playmate;
import com.kmu.gameplay.exception.BusinessException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** 陪玩师业务层：所有校验都集中在这里，Servlet 只做取参和转发 */
public class PlaymateService {

    private final PlaymateDao dao = new PlaymateDao();

    public List<Playmate> listAll() throws SQLException {
        return dao.findAll();
    }

    public int create(String nickname, String gameName, String priceText) throws SQLException, BusinessException {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new BusinessException("陪玩师昵称不能为空");
        }
        if (nickname.trim().length() > 50) {
            throw new BusinessException("陪玩师昵称不能超过 50 个字符");
        }
        if (gameName == null || gameName.trim().isEmpty()) {
            throw new BusinessException("擅长游戏不能为空");
        }
        BigDecimal price;
        try {
            price = new BigDecimal(priceText == null ? "" : priceText.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("时薪必须是数字，例如 30.00");
        }
        if (price.compareTo(BigDecimal.ONE) < 0 || price.compareTo(new BigDecimal("999")) > 0) {
            throw new BusinessException("时薪必须在 1 ~ 999 元之间");
        }
        Playmate p = new Playmate(nickname.trim(), gameName.trim(), price);
        p.setStatus(0);
        return dao.insert(p);
    }
}
