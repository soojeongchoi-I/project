/**
 * 공지목록 페이지
 * NOT001 - 공지사항 목록 관리
 */
import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import type { RootState } from '@/store';
import {
    Card,
    Table,
    Button,
    Space,
    Input,
    Tag,
    Pagination,
    message,
    Typography,
} from 'antd';
import {
    SearchOutlined,
    PushpinFilled,
    PlusOutlined,
    ReloadOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table/interface';
import { noticeService } from '@/services/noticeService';
import { Notice } from '@/types';
import './NoticeListPage.css';

const { Title, Text } = Typography;

const NoticeListPage: React.FC = () => {
    const navigate = useNavigate();
    const user = useSelector((state: RootState) => state.auth.user);
    const isAdmin = user?.roleId === 'ADMIN';

    // 상태 관리 (레거시 패턴: 개별 useState)
    const [loading, setLoading] = useState(false);
    const [dataSource, setDataSource] = useState<Notice[]>([]);
    const [total, setTotal] = useState(0);
    const [page, setPage] = useState(1);
    const [pageSize, setPageSize] = useState(10);
    const [keyword, setKeyword] = useState('');

    // 데이터 조회 (레거시 패턴: 컴포넌트 내부 함수)
    const fetchData = useCallback(async (currentPage = page) => {
        setLoading(true);
        try {
            const response = await noticeService.list({
                page: currentPage, // Backend uses 1-based indexing
                size: pageSize,
                keyword,
            });

            if (response.success && response.data) {
                setDataSource(response.data.content);
                setTotal(response.data.totalCount);

                if (response.data.content.length === 0) {
                    message.info('조회된 데이터가 없습니다.');
                }
            } else {
                message.error(response.message || '데이터 조회에 실패했습니다.');
            }
        } catch (error: any) {
            console.error('데이터 조회 오류:', error);
            const errorMessage = error?.response?.data?.message || error?.message || '데이터 조회 중 오류가 발생했습니다.';
            message.error(errorMessage);
        } finally {
            setLoading(false);
        }
    }, [page, pageSize, keyword]);

    // 초기 로드
    useEffect(() => {
        fetchData();
    }, []);

    // 검색
    const handleSearch = () => {
        setPage(1);
        fetchData(1);
    };

    // 초기화
    const handleReset = () => {
        setKeyword('');
        setPage(1);
        fetchData(1);
    };

    // 페이지 변경
    const handlePageChange = (newPage: number, newPageSize: number) => {
        setPage(newPage);
        setPageSize(newPageSize);
        fetchData(newPage);
    };

    // 테이블 컬럼 정의
    const columns: ColumnsType<Notice> = [
        {
            title: '번호',
            dataIndex: 'noticeId',
            key: 'noticeId',
            width: 80,
            align: 'center',
        },
        {
            title: '제목',
            dataIndex: 'title',
            key: 'title',
            render: (text: string, record: Notice) => (
                <Space>
                    {record.pinYn === 'Y' && <PushpinFilled style={{ color: '#faad14' }} />}
                    {record.lvl === '3' && <Tag color="red">긴급</Tag>}
                    {record.lvl === '2' && <Tag color="orange">중요</Tag>}
                    {record.lvl === '1' && <Tag color="default">일반</Tag>}
                    <a className="notice-list__title-link" onClick={() => navigate(`/notices/${record.noticeId}`)}>
                        {text}
                    </a>
                </Space>
            ),
        },
        {
            title: '작성자',
            dataIndex: 'regUserId',
            key: 'regUserId',
            width: 120,
            align: 'center',
        },
        {
            title: '등록일',
            dataIndex: 'regDt',
            key: 'regDt',
            width: 120,
            align: 'center',
        },
        {
            title: '조회수',
            dataIndex: 'viewCnt',
            key: 'viewCnt',
            width: 100,
            align: 'center',
            render: (cnt: number) => cnt.toLocaleString(),
        },
    ];

    return (
        <div className="notice-page">
            {/* 페이지 헤더 */}
            <div className="page-header">
                <Title level={4} style={{ margin: 0, marginBottom: 4 }}>
                    공지사항
                </Title>
                <Text type="secondary" style={{ fontSize: 13 }}>공지사항을 조회하고 관리합니다.</Text>
            </div>

            {/* 검색 영역 */}
            <Card className="search-card" size="small">
                <Space>
                    <Input
                        placeholder="제목 + 내용 검색"
                        style={{ width: 300 }}
                        value={keyword}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setKeyword(e.target.value)}
                        onPressEnter={handleSearch}
                        prefix={<SearchOutlined />}
                    />
                    <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
                        조회
                    </Button>
                    <Button icon={<ReloadOutlined />} onClick={handleReset}>
                        초기화
                    </Button>
                    {isAdmin && (
                        <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/admin/notices/create')}>
                            등록
                        </Button>
                    )}
                </Space>
            </Card>

            {/* 테이블 영역 */}
            <Card size="small">
                <div style={{ marginBottom: 12 }}>
                    <Text type="secondary">
                        총 {total.toLocaleString()}건
                    </Text>
                </div>

                <Table
                    dataSource={dataSource}
                    columns={columns}
                    rowKey="noticeId"
                    loading={loading}
                    pagination={false}
                    className="notice-list__table"
                    rowClassName={(record) => record.pinYn === 'Y' ? 'notice-list__pinned-row' : ''}
                />

                <div className="notice-list__pagination">
                    <Pagination
                        current={page}
                        total={total}
                        pageSize={pageSize}
                        onChange={handlePageChange}
                        showSizeChanger
                        showTotal={(total) => `총 ${total}건`}
                        pageSizeOptions={['10', '20', '50']}
                    />
                </div>
            </Card>
        </div>
    );
};

export default NoticeListPage;
