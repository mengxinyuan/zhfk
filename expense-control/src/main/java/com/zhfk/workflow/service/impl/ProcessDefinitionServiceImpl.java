package com.zhfk.workflow.service.impl;

import com.zhfk.workflow.service.ProcessDefinitionService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class ProcessDefinitionServiceImpl implements ProcessDefinitionService {

    @Autowired
    private RepositoryService repositoryService;

    @Override
    public Deployment deployProcess(String processName, String bpmnXml) {
        try (InputStream inputStream = new ByteArrayInputStream(bpmnXml.getBytes())) {
            return repositoryService.createDeployment()
                    .name(processName)
                    .addInputStream(processName + ".bpmn", inputStream)
                    .deploy();
        } catch (IOException e) {
            throw new RuntimeException("部署流程失败", e);
        }
    }

    @Override
    public List<ProcessDefinition> listProcessDefinitions() {
        ProcessDefinitionQuery query = repositoryService.createProcessDefinitionQuery()
                .latestVersion()
                .orderByProcessDefinitionName()
                .asc();
        return query.list();
    }

    @Override
    public String getProcessDefinitionXml(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .singleResult();
        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在");
        }
        try (InputStream inputStream = repositoryService.getResourceAsStream(
                processDefinition.getDeploymentId(),
                processDefinition.getResourceName())) {
            byte[] bytes = inputStream.readAllBytes();
            return new String(bytes);
        } catch (IOException e) {
            throw new RuntimeException("获取流程定义XML失败", e);
        }
    }

    @Override
    public void activateProcessDefinition(String processDefinitionId) {
        repositoryService.activateProcessDefinitionById(processDefinitionId, true, null);
    }

    @Override
    public void suspendProcessDefinition(String processDefinitionId) {
        repositoryService.suspendProcessDefinitionById(processDefinitionId, true, null);
    }

    @Override
    public void deleteProcessDefinition(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .singleResult();
        if (processDefinition != null) {
            repositoryService.deleteDeployment(processDefinition.getDeploymentId(), true);
        }
    }
}
