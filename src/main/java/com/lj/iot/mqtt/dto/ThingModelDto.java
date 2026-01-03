package com.lj.iot.mqtt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThingModelDto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<ThingModelPropertyDto> properties;

    public Map<String, ThingModelPropertyDto> thingModel2Map() {
        //物理模型属性List 2 Map
        Map<String, ThingModelPropertyDto> thingModelPropertyMap = new HashMap<>();
        for (ThingModelPropertyDto property : this.getProperties()) {
            thingModelPropertyMap.put(property.getIdentifier(), property);
        }
        return thingModelPropertyMap;
    }

    /**
     * 获取 identifier set
     *
     * @return
     */
    public Set<String> identifierSet() {
        Set<String> set = new HashSet<>();
        for (ThingModelPropertyDto property : this.getProperties()) {
            set.add(property.getIdentifier());
        }
        return set;
    }

    public static Boolean thingModelPropertyCopy(ThingModelDto source, ThingModelDto target) {
        Map<String, ThingModelPropertyDto> mapTarget = target.thingModel2Map();
        List<ThingModelPropertyDto> changeThingModelProperties = source.getProperties();
        boolean flag = false;
        for (ThingModelPropertyDto changeProperty : changeThingModelProperties) {
            ThingModelPropertyDto thingModelProperty = mapTarget.get(changeProperty.getIdentifier());
            if (thingModelProperty != null) {
                thingModelProperty.setValue(changeProperty.getValue());
                flag = true;
            }
        }
        return flag;
    }

    public void thingModelPropertyExtend(ThingModelDto source) {
        List<ThingModelPropertyDto> targetProperties = this.getProperties();
        Map<String, ThingModelPropertyDto> sourceMap = source.thingModel2Map();

        ThingModelPropertyDto sourceProperty;
        for (ThingModelPropertyDto targetProperty : targetProperties) {
            sourceProperty = sourceMap.get(targetProperty.getIdentifier());
            if(sourceProperty == null){
                continue;
            }

            targetProperty.setName(sourceProperty.getName());
            targetProperty.setDataType(sourceProperty.getDataType());
        }
    }


    //**单火二路和单火三路的逻辑和以前的不一样
    public void thingSwitchModelPropertyExtend(ThingModelDto source) {
        List<ThingModelPropertyDto> targetProperties = this.getProperties();
        Map<String, ThingModelPropertyDto> sourceMap = source.thingModel2Map();

        ThingModelPropertyDto sourceProperty;
        for (ThingModelPropertyDto targetProperty : targetProperties) {
            sourceProperty = sourceMap.get(targetProperty.getIdentifier());
            if(sourceProperty == null){
                continue;
            }

            sourceProperty.setValue(targetProperty.getValue());
        }
        targetProperties.clear();
        for (Map.Entry<String, ThingModelPropertyDto> entry: sourceMap.entrySet()){
            ThingModelPropertyDto targetProperty = new ThingModelPropertyDto();
            targetProperty.setName(entry.getValue().getName());
            targetProperty.setValue(entry.getValue().getValue());
            targetProperty.setIdentifier(entry.getValue().getIdentifier());
            targetProperty.setDataType(entry.getValue().getDataType());
            targetProperties.add(targetProperty);
        }
    }


    public ThingModelDto simpleThingModel() {
        return ThingModelDto.builder()
                .properties(simpleProperties())
                .build();
    }

    public List<ThingModelPropertyDto> simpleProperties() {
        List<ThingModelPropertyDto> simpleProperties = new ArrayList<>();
        for (ThingModelPropertyDto property : this.getProperties()) {
            if (property.getDataType().getType().equals("struct")) {
                simpleProperties.add(ThingModelPropertyDto.builder()
                        .identifier(property.getIdentifier())
                        .value(property.getValue())
                        .build());
            } else {
                simpleProperties.add(ThingModelPropertyDto.builder()
                        .identifier(property.getIdentifier())
                        .value(property.getValue() + "")
                        .build());
            }
        }
        return simpleProperties;
    }


    /**
     * 属性相同
     *
     * @return
     */
    public Boolean eqIdentifier(ThingModelDto target) {
        Set<String> sourceSet = this.identifierSet();
        Set<String> targetSet = target.identifierSet();

        for (String key : sourceSet) {
            if (!targetSet.contains(key)) {
                return false;
            }
            targetSet.remove(key);
        }
        for (String key : targetSet) {
            if (!sourceSet.contains(key)) {
                return false;
            }
        }
        return true;
    }
}
