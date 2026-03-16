package com.zoo.service.common.impl;

import com.zoo.mapper.AnimalMapper;
import com.zoo.model.entity.Animal;
import com.zoo.service.common.CommonService;
import com.zoo.utils.ImageRecognizeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CommonServiceImpl implements CommonService {

    @Resource
    private AnimalMapper animalMapper;

    @Resource
    private ImageRecognizeUtil imageRecognizeUtil;

    // 未识别到动物
    private static final String UNKNOWN_ANIMAL = "未知动物";
    // 图片识别失败
    private static final String IMAGE_RECOGNIZE_FAILED = "图片识别失败";

    @Override
    public String recognizeAnimal(String imageUrl) {
        List<Animal> list = animalMapper.list(new Animal());
        Set<String> nameSet = list.stream()
                .map(Animal::getName)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        if (nameSet.isEmpty()) {
            return IMAGE_RECOGNIZE_FAILED;
        }
        String candidateNames = String.join("、", nameSet);
        String prompt = "请识别图片中的动物，必须从以下园内动物名称中选择一个最匹配的答案，只返回动物名称，不要其他说明。若无法匹配或无法识别，请只返回：未知动物。候选名称：" + candidateNames;
        try {
            String name = imageRecognizeUtil.recognize(imageUrl, prompt);
            log.info("识别结果：{}", name);
            if (name == null || name.isEmpty() || name.equals(UNKNOWN_ANIMAL) || !nameSet.contains(name)) {
                return IMAGE_RECOGNIZE_FAILED;
            }
            Animal animal=animalMapper.selectByName(name);
            return animal.getDescription();
        } catch (Exception e) {
            return IMAGE_RECOGNIZE_FAILED;
        }
    }
}
