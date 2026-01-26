import React from 'react';
import { Card, Typography, List } from 'antd';
import { Link } from '@umijs/max';

const { Title } = Typography;

const items = [
  { title: '多彩天气 - 隐私政策', to: '/app/policies/duocai-weather-privacy' },
  { title: '多彩天气 - 用户协议', to: '/app/policies/duocai-weather-agreement' },
  { title: '轻氧运动 - 隐私政策', to: '/app/policies/qingyang-sport-privacy' },
  { title: '轻氧运动 - 用户协议', to: '/app/policies/qingyang-sport-agreement' },
  { title: '知酶食界 - 隐私政策', to: '/app/policies/zhimei-food-privacy' },
  { title: '知酶食界 - 用户协议', to: '/app/policies/zhimei-food-agreement' },
];

const PoliciesIndex: React.FC = () => {
  return (
    <div style={{ minHeight: '100vh', padding: 24, background: '#fff' }}>
      <div style={{ maxWidth: 1000, margin: '0 auto' }}>
        <Card bodyStyle={{ padding: 32 }}>
          <Title level={2}>文档列表</Title>
          <List
            dataSource={items}
            renderItem={(item) => (
              <List.Item>
                <Link to={item.to}>{item.title}</Link>
              </List.Item>
            )}
          />
        </Card>
      </div>
    </div>
  );
};

export default PoliciesIndex;


