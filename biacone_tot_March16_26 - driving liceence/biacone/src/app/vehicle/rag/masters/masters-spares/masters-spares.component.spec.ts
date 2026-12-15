import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersSparesComponent } from './masters-spares.component';

describe('MastersSparesComponent', () => {
  let component: MastersSparesComponent;
  let fixture: ComponentFixture<MastersSparesComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersSparesComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersSparesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
