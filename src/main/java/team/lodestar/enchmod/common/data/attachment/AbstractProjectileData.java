package team.lodestar.enchmod.common.data.attachment;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractProjectileData {
    protected List<ProjectileDataType> dataTypes = new ArrayList<>();

    public AbstractProjectileData() {
    }

    public AbstractProjectileData(List<ProjectileDataType> dataTypes) {
        this.dataTypes = new ArrayList<>(dataTypes);
    }

    protected ProjectileDataType addDataType(String name, float defaultValue) {
        for (ProjectileDataType dataType : dataTypes) {
            if (dataType.getType().equals(name)) {
                return dataType;
            }
        }
        var data = new ProjectileDataType(name, defaultValue);
        dataTypes.add(data);
        return data;
    }

    public void syncData(List<ProjectileDataType> inbound) {
        for (ProjectileDataType type : dataTypes) {
            for (ProjectileDataType inboundType : inbound) {
                if (type.getType().equals(inboundType.getType())) {
                    type.setValue(inboundType.getValue());
                }
            }
        }
    }

    public void setData(List<ProjectileDataType> dataTypes) {
        this.dataTypes = dataTypes;
    }

    public List<ProjectileDataType> getData() {
        return dataTypes;
    }

    public List<ProjectileDataType> getDirtyData() {
        return dataTypes.stream().filter(ProjectileDataType::isDirty).toList();
    }
}