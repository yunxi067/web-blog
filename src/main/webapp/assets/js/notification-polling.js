/**
 * 通知轮询脚本 - 模拟托盘通知
 * 在所有需要显示通知的页面引入此脚本
 */
(function() {
    'use strict';
    
    const ctx = window.CONTEXT_PATH || '';
    const POLL_INTERVAL = 30000; // 30秒轮询一次
    let lastCount = 0;
    let pollingTimer = null;
    
    // 检查用户是否登录
    function isUserLoggedIn() {
        // 通过检查页面中是否有登录用户标识来判断
        const loginIndicator = document.querySelector('[data-logged-in]');
        return loginIndicator && loginIndicator.getAttribute('data-logged-in') === 'true';
    }
    
    // 获取未读通知数量
    function checkNotifications() {
        if (!isUserLoggedIn()) {
            return;
        }
        
        fetch(ctx + '/notifications/api/unread-count', {
            method: 'GET',
            headers: {
                'Accept': 'application/json'
            }
        })
        .then(res => {
            if (!res.ok) throw new Error('Network response was not ok');
            return res.json();
        })
        .then(data => {
            if (data.loggedIn && data.count !== undefined) {
                const count = data.count;
                updateNotificationBadge(count);
                
                // 如果有新通知（数量增加），显示提示
                if (count > lastCount && lastCount > 0) {
                    showNotificationToast('您有 ' + count + ' 条未读通知');
                    // 可选：播放提示音
                    playNotificationSound();
                }
                lastCount = count;
            }
        })
        .catch(err => {
            console.log('检查通知失败:', err);
        });
    }
    
    // 更新通知徽章
    function updateNotificationBadge(count) {
        const badge = document.getElementById('notificationBadge');
        const link = document.getElementById('notificationLink');
        
        if (!badge || !link) return;
        
        if (count > 0) {
            badge.textContent = count;
            badge.style.display = 'inline';
            // 添加闪烁动画
            badge.classList.add('notification-badge--active');
        } else {
            badge.style.display = 'none';
            badge.classList.remove('notification-badge--active');
        }
    }
    
    // 显示通知提示（模拟托盘通知）
    function showNotificationToast(message) {
        // 移除已存在的提示
        const existing = document.getElementById('notification-toast');
        if (existing) {
            existing.remove();
        }
        
        // 创建提示气泡
        const toast = document.createElement('div');
        toast.id = 'notification-toast';
        toast.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: #333;
            color: white;
            padding: 12px 20px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.2);
            z-index: 10000;
            animation: slideInRight 0.3s ease;
            cursor: pointer;
            max-width: 300px;
        `;
        toast.innerHTML = '🔔 ' + message;
        
        // 添加动画样式
        if (!document.getElementById('notification-animations')) {
            const style = document.createElement('style');
            style.id = 'notification-animations';
            style.textContent = `
                @keyframes slideInRight {
                    from { transform: translateX(100%); opacity: 0; }
                    to { transform: translateX(0); opacity: 1; }
                }
                .notification-badge--active {
                    animation: pulse 1.5s ease-in-out infinite;
                }
                @keyframes pulse {
                    0%, 100% { opacity: 1; }
                    50% { opacity: 0.6; }
                }
            `;
            document.head.appendChild(style);
        }
        
        document.body.appendChild(toast);
        
        // 点击跳转到通知页面
        toast.onclick = () => {
            window.location.href = ctx + '/notifications';
        };
        
        // 3秒后自动消失
        setTimeout(() => {
            toast.style.animation = 'slideInRight 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }
    
    // 播放提示音（可选）
    function playNotificationSound() {
        // 使用 Web Audio API 生成简单的提示音
        try {
            const audioContext = new (window.AudioContext || window.webkitAudioContext)();
            const oscillator = audioContext.createOscillator();
            const gainNode = audioContext.createGain();
            
            oscillator.connect(gainNode);
            gainNode.connect(audioContext.destination);
            
            oscillator.frequency.value = 800;
            oscillator.type = 'sine';
            
            gainNode.gain.setValueAtTime(0.3, audioContext.currentTime);
            gainNode.gain.exponentialRampToValueAtTime(0.01, audioContext.currentTime + 0.2);
            
            oscillator.start(audioContext.currentTime);
            oscillator.stop(audioContext.currentTime + 0.2);
        } catch (e) {
            // 浏览器不支持或用户未交互，静默失败
            console.log('无法播放提示音:', e);
        }
    }
    
    // 初始化
    function init() {
        if (!isUserLoggedIn()) {
            return;
        }
        
        // 立即检查一次
        checkNotifications();
        
        // 设置定时轮询
        pollingTimer = setInterval(checkNotifications, POLL_INTERVAL);
        
        // 页面获得焦点时也检查
        window.addEventListener('focus', checkNotifications);
        
        // 页面隐藏时停止轮询，显示时恢复
        document.addEventListener('visibilitychange', () => {
            if (document.hidden) {
                if (pollingTimer) {
                    clearInterval(pollingTimer);
                    pollingTimer = null;
                }
            } else {
                if (!pollingTimer) {
                    checkNotifications();
                    pollingTimer = setInterval(checkNotifications, POLL_INTERVAL);
                }
            }
        });
    }
    
    // DOM 加载完成后初始化
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
    
    // 导出到全局，方便手动触发
    window.NotificationPolling = {
        check: checkNotifications,
        stop: () => {
            if (pollingTimer) {
                clearInterval(pollingTimer);
                pollingTimer = null;
            }
        }
    };
})();


