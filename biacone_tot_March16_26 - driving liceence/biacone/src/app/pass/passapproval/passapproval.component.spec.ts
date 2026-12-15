import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassapprovalComponent } from './passapproval.component';

describe('PassapprovalComponent', () => {
  let component: PassapprovalComponent;
  let fixture: ComponentFixture<PassapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
