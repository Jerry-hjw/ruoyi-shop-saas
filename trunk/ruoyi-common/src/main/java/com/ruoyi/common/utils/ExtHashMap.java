package com.ruoyi.common.utils;

import java.util.HashMap;
import java.util.Map;

/**
 *	拓展 HashMap 类
 *	实现	.put().put() 的形式添加元素
 *	或者	.remove().remove() 的形式删除元素
 *
 * @author yuelong.liang
 *
 * @param <K> key
 * @param <V> value
 */
public class ExtHashMap<K, V> extends HashMap<K, V> {

	private static final long serialVersionUID = -1291228975586455754L;

	public ExtHashMap() {

	}

	public ExtHashMap(int initialCapacity) {
		super(initialCapacity);
	}

	public ExtHashMap(int initialCapacity, float loadFactor) {
		super(initialCapacity, loadFactor);
	}

	public ExtHashMap(Map<? extends K, ? extends V> map) {
		super(map);
	}

	public ExtHashMap(K key, V value) {
		this.put(key, value);
	}


	public ExtHashMap<K, V> extPut(K key, V value) {
		this.put(key, value);
		return this;
	}

	public ExtHashMap<K, V> extPutAll(Map<? extends K, ? extends V> map) {
		this.putAll(map);
		return this;
	}

	public ExtHashMap<K, V> extRemove(K key) {
		this.remove(key);
		return this;
	}

	public ExtHashMap<K, V> extClear() {
		super.clear();
		return this;
	}

}
