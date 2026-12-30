// assets/charts.js
(function() {
  var style = getComputedStyle(document.documentElement);
  var accent = style.getPropertyValue('--accent').trim() || '#1e40af';
  var accent2 = style.getPropertyValue('--accent2').trim() || '#dc2626';
  var accent3 = style.getPropertyValue('--accent3').trim() || '#059669';
  var ink = style.getPropertyValue('--ink').trim() || '#1a1a2e';
  var muted = style.getPropertyValue('--muted').trim() || '#5a6478';
  var rule = style.getPropertyValue('--rule').trim() || '#e5e7eb';
  var bg2 = style.getPropertyValue('--bg2').trim() || '#ffffff';

  // --- Chart 1: Material Share Pie ---
  var c1 = echarts.init(document.getElementById('chart-material-share'), null, { renderer: 'svg' });
  c1.setOption({
    animation: false,
    tooltip: { trigger: 'item', appendToBody: true, formatter: '{b}: {c}% ({d}%)' },
    legend: { bottom: 0, textStyle: { color: muted, fontSize: 12 }, itemWidth: 14, itemHeight: 14 },
    color: [accent, accent2, accent3, '#7c3aed'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: bg2, borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{c}%', color: ink, fontSize: 13, fontWeight: 600 },
      data: [
        { value: 42, name: 'PLA 系列' },
        { value: 28, name: 'ABS 系列' },
        { value: 18, name: 'PETG 系列' },
        { value: 12, name: '其他（TPU/尼龙/碳纤维等）' }
      ]
    }]
  });
  window.addEventListener('resize', function() { c1.resize(); });

  // --- Chart 2: PDF Forecast Line ---
  var c2 = echarts.init(document.getElementById('chart-pdf-forecast'), null, { renderer: 'svg' });
  c2.setOption({
    animation: false,
    tooltip: { trigger: 'axis', appendToBody: true, valueFormatter: function(v) { return v + ' 亿美元'; } },
    grid: { left: 60, right: 30, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      name: '年份',
      data: ['2025', '2026', '2027', '2028', '2029', '2030', '2031', '2032', '2033', '2034'],
      axisLine: { lineStyle: { color: rule } },
      axisLabel: { color: muted, fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      name: '市场规模（亿美元）',
      axisLine: { lineStyle: { color: rule } },
      axisLabel: { color: muted, fontSize: 12 },
      splitLine: { lineStyle: { color: rule, type: 'dashed' } }
    },
    series: [{
      name: 'FDM 耗材市场',
      type: 'line',
      smooth: false,
      data: [12.7, 14.3, 16.2, 18.3, 20.7, 23.4, 26.5, 29.9, 35.0, 38.3],
      itemStyle: { color: accent },
      lineStyle: { color: accent, width: 3 },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: accent + '55' },
            { offset: 1, color: accent + '05' }
          ]
        }
      },
      label: { show: true, position: 'top', formatter: '{c}', color: accent, fontSize: 11, fontWeight: 600 }
    }]
  });
  window.addEventListener('resize', function() { c2.resize(); });

  // --- Chart 3: Radar ---
  var c3 = echarts.init(document.getElementById('chart-radar'), null, { renderer: 'svg' });
  c3.setOption({
    animation: false,
    tooltip: { appendToBody: true },
    legend: { bottom: 0, textStyle: { color: muted }, itemWidth: 14 },
    radar: {
      indicator: [
        { name: '市场规模增长', max: 10 },
        { name: '利润空间', max: 10 },
        { name: '竞争烈度（分数越高压力越小）', max: 10 },
        { name: '政策监管风险（分数越低风险越大）', max: 10 },
        { name: '供应链稳定性', max: 10 },
        { name: '海外需求趋势', max: 10 },
        { name: '准入门槛（分数越低门槛越低）', max: 10 }
      ],
      center: ['50%', '50%'],
      radius: '62%',
      axisName: { color: ink, fontSize: 11 },
      splitLine: { lineStyle: { color: rule } },
      splitArea: { areaStyle: { color: ['#fafafa', '#ffffff'] } },
      axisLine: { lineStyle: { color: rule } }
    },
    series: [{
      type: 'radar',
      data: [
        {
          name: '3D 打印耗材',
          value: [8.5, 8.0, 5.0, 5.5, 7.0, 8.5, 7.0],
          itemStyle: { color: accent },
          areaStyle: { color: accent + '55' },
          lineStyle: { color: accent, width: 2 }
        },
        {
          name: '传统五金',
          value: [4.0, 3.5, 8.5, 4.5, 7.5, 4.0, 5.0],
          itemStyle: { color: accent2 },
          areaStyle: { color: accent2 + '33' },
          lineStyle: { color: accent2, width: 2 }
        }
      ]
    }]
  });
  window.addEventListener('resize', function() { c3.resize(); });

  // --- Chart 4: Scale Comparison Bar (log) ---
  var c4 = echarts.init(document.getElementById('chart-scale-compare'), null, { renderer: 'svg' });
  c4.setOption({
    animation: false,
    tooltip: { trigger: 'axis', appendToBody: true, axisPointer: { type: 'shadow' }, valueFormatter: function(v) { return v + ' 亿美元'; } },
    grid: { left: 120, right: 30, top: 40, bottom: 40 },
    xAxis: {
      type: 'value',
      name: '市场规模（亿美元，对数刻度）',
      axisLabel: { color: muted, fontSize: 12 },
      splitLine: { lineStyle: { color: rule, type: 'dashed' } },
      axisLine: { lineStyle: { color: rule } }
    },
    yAxis: {
      type: 'category',
      data: ['中国五金制品出口总额（2024）', '全球 FDM 耗材市场（2025）'],
      axisLabel: { color: ink, fontSize: 13, fontWeight: 600 },
      axisLine: { lineStyle: { color: rule } }
    },
    series: [{
      type: 'bar',
      barWidth: 34,
      data: [
        { value: 1636, itemStyle: { color: accent2 } },
        { value: 14, itemStyle: { color: accent } }
      ],
      label: { show: true, position: 'right', formatter: function(p) {
        return p.value + ' 亿美元 (' + (p.dataIndex === 1 ? '五金的 0.86%' : '大盘基准') + ')';
      }, color: ink, fontSize: 11, fontWeight: 600 },
      itemStyle: { borderRadius: [0, 4, 4, 0] }
    }]
  });
  window.addEventListener('resize', function() { c4.resize(); });
})();
