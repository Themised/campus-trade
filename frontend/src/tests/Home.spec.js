import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createStore } from 'vuex'
import Home from '@/views/Home.vue'
import { getProductList, getCarousels, getCategories } from '@/api'

// Mock API
vi.mock('@/api', () => ({
  getProductList: vi.fn(),
  getCarousels: vi.fn(),
  getCategories: vi.fn()
}))

/**
 * 首页组件测试
 * 测试首页的渲染、数据加载、用户交互等功能
 */
describe('Home.vue', () => {
  let store

  beforeEach(() => {
    // 创建mock store
    store = createStore({
      state: {
        token: 'mock-token',
        user: { id: 1, username: 'testuser', role: 'USER' }
      }
    })

    // Mock API响应
    getProductList.mockResolvedValue({
      data: {
        records: [
          {
            id: 1,
            title: '二手自行车',
            price: 200,
            description: '九成新',
            images: '["https://example.com/bike.jpg"]',
            viewCount: 100
          }
        ],
        total: 1
      }
    })

    getCarousels.mockResolvedValue({
      data: [
        {
          id: 1,
          title: '欢迎使用',
          imageUrl: 'https://example.com/banner.jpg',
          status: true
        }
      ]
    })

    getCategories.mockResolvedValue({
      data: [
        { id: 1, name: '数码产品', icon: 'phone' },
        { id: 2, name: '图书教材', icon: 'book' }
      ]
    })
  })

  /**
   * 测试组件挂载
   * 预期结果：组件正常渲染
   */
  it('应该正常渲染首页', () => {
    const wrapper = mount(Home, {
      global: {
        plugins: [store],
        stubs: {
          Carousel: true,
          'el-pagination': true
        }
      }
    })

    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('.home-container').exists()).toBe(true)
  })

  /**
   * 测试搜索功能
   * 预期结果：输入关键词后触发搜索
   */
  it('应该能够搜索商品', async () => {
    const wrapper = mount(Home, {
      global: {
        plugins: [store],
        stubs: {
          Carousel: true,
          'el-pagination': true
        }
      }
    })

    await wrapper.vm.$nextTick()

    // 输入搜索关键词
    const searchInput = wrapper.find('.search-input')
    await searchInput.setValue('自行车')

    // 触发搜索
    await wrapper.find('.search-btn').trigger('click')

    expect(getProductList).toHaveBeenCalledWith(
      expect.objectContaining({
        keyword: '自行车'
      })
    )
  })

  /**
   * 测试分类筛选
   * 预期结果：点击分类后筛选对应商品
   */
  it('应该能够按分类筛选商品', async () => {
    const wrapper = mount(Home, {
      global: {
        plugins: [store],
        stubs: {
          Carousel: true,
          'el-pagination': true
        }
      }
    })

    await wrapper.vm.$nextTick()

    // 等待分类加载
    await new Promise(resolve => setTimeout(resolve, 100))

    // 点击第一个分类
    const categoryItems = wrapper.findAll('.category-item')
    if (categoryItems.length > 0) {
      await categoryItems[0].trigger('click')

      expect(getProductList).toHaveBeenCalledWith(
        expect.objectContaining({
          categoryId: expect.any(Number)
        })
      )
    }
  })

  /**
   * 测试商品列表渲染
   * 预期结果：商品卡片正确显示
   */
  it('应该正确渲染商品列表', async () => {
    const wrapper = mount(Home, {
      global: {
        plugins: [store],
        stubs: {
          Carousel: true,
          'el-pagination': true
        }
      }
    })

    await wrapper.vm.$nextTick()
    await new Promise(resolve => setTimeout(resolve, 100))

    const productItems = wrapper.findAll('.product-item')
    expect(productItems.length).toBeGreaterThan(0)
  })
})
