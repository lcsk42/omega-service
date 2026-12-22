package com.lcsk42.biz.admin.support;

import java.util.Set;

public record DataScopeResult(boolean all,Set<Long>userOrgIds,Set<Long>selfUserIds,Set<Long>orgIds){

public static final DataScopeResult ALL=new DataScopeResult(true,Set.of(),Set.of(),Set.of());

public static final DataScopeResult EMPTY=new DataScopeResult(false,Set.of(),Set.of(),Set.of());

public boolean hasNoUserAccess(){return!all&&userOrgIds.isEmpty()&&selfUserIds.isEmpty();}}
