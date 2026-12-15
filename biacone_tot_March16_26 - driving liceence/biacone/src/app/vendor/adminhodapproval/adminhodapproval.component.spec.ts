import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminhodapprovalComponent } from './adminhodapproval.component';

describe('AdminhodapprovalComponent', () => {
  let component: AdminhodapprovalComponent;
  let fixture: ComponentFixture<AdminhodapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ AdminhodapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AdminhodapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
