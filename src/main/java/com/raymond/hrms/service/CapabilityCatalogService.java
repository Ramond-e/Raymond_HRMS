package com.raymond.hrms.service;

import com.raymond.hrms.entity.Skill;
import com.raymond.hrms.entity.Training;
import com.raymond.hrms.repository.SkillRepository;
import com.raymond.hrms.repository.TrainingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CapabilityCatalogService {

    @Autowired
    private SkillRepository skillRepository;
    @Autowired
    private TrainingRepository trainingRepository;

    public List<Skill> listSkills() { return skillRepository.findAll(); }
    public List<Training> listTrainings() { return trainingRepository.findAll(); }
}
